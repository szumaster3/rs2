const byId = id => document.getElementById(id);
const skills = [
    'Attack', 'Defence', 'Strength', 'Hitpoints', 'Ranged', 'Prayer', 'Magic', 'Cooking',
    'Woodcutting', 'Fletching', 'Fishing', 'Firemaking', 'Crafting', 'Smithing', 'Mining',
    'Herblore', 'Agility', 'Thieving', 'Slayer', 'Farming', 'Runecrafting', 'Hunter',
    'Construction', 'Summoning'
];
const displayedSkills = ['Overall', ...skills];
const categories = {
    quest: 'Quests', skill: 'Skills', drop: 'Rare drops', boss: 'Boss kills',
    minigame: 'Minigames', clue: 'Treasure Trails', music: 'Music', pvp: 'PvP', milestone: 'Milestones'
};
const filter = byId('filter');
for (const [value, label] of Object.entries(categories)) {
    filter.add(new Option(label, value));
}

let player = '';
let events = [];
let profile = {};
let questTab = 'completed';
let pendingRefresh;

function element(tag, text = '') {
    const node = document.createElement(tag);
    node.textContent = text;
    return node;
}

function createPager(list, controls, pageSize, emptyText) {
    const [first, previous, label, next, last] = controls.children;
    let entries;
    let page = 0;
    let pageCount = 1;

    function render() {
        pageCount = Math.max(1, Math.ceil(entries.length / pageSize));
        page = Math.min(page, pageCount - 1);
        const items = entries.slice(page * pageSize, (page + 1) * pageSize).map(name => {
            const item = element('li', name);
            item.title = name;
            return item;
        });
        if (!items.length) {
            const item = element('li', emptyText);
            item.className = 'empty';
            items.push(item);
        }
        list.replaceChildren(...items);
        label.textContent = `Page ${page + 1} of ${pageCount}`;
        first.disabled = previous.disabled = page === 0;
        next.disabled = last.disabled = page === pageCount - 1;
    }

    first.onclick = () => { page = 0; render(); };
    previous.onclick = () => { page--; render(); };
    next.onclick = () => { page++; render(); };
    last.onclick = () => { page = pageCount - 1; render(); };

    return (values, reset = false) => {
        if (!reset && entries?.length === values.length && entries.every((name, i) => name === values[i])) return;
        if (reset) page = 0;
        entries = values;
        render();
    };
}

const renderQuests = createPager(byId('questList'), byId('questPager'), 8, 'No quests to display.');
const renderFriends = createPager(byId('friendList'), byId('friendPager'), 20, 'No friends to display.');

function renderEvents(root, items, emptyMessage) {
    const content = JSON.stringify(items);
    if (root.dataset.content === content) return;
    root.dataset.content = content;
    const existing = new Set([...root.children].map(row => row.dataset.id));
    const opened = new Set([...root.querySelectorAll('details[open]')].map(row => row.dataset.id));
    const entries = items.length ? items : [{id: 'empty', title: 'No recent events', description: emptyMessage}];
    root.replaceChildren(...entries.map((entry, index) => {
        const detail = element('details');
        detail.dataset.id = entry.id;
        detail.open = existing.has(entry.id) ? opened.has(entry.id) : index === 0;
        const description = element('p', entry.description || entry.title);
        if (entry.created) {
            const date = new Date(entry.created);
            const time = element('time', date.toLocaleString('en-GB'));
            time.dateTime = entry.created;
            description.append(time);
        }
        detail.append(element('summary', entry.title), description);
        return detail;
    }));
}

const skillLevels = displayedSkills.map(name => {
    const tile = element('div');
    tile.className = 'skill';
    if (name === 'Overall') {
        tile.classList.add('overall');
        tile.title = 'Total Level';
    } else {
        tile.title = name;
        const icon = new Image();
        const iconName = name === 'Runecrafting' ? 'runecraft' : name.toLowerCase();
        icon.src = 'img/hiscores/skill_icon_' + iconName + '1eccb.gif';
        icon.alt = name;
        tile.append(icon);
    }
    const level = element('span');
    tile.append(level);
    const grid = byId('skills');
    grid.insertBefore(tile, grid.lastElementChild);
    return level;
});

function render(resetQuestPage = false, resetFriendPage = resetQuestPage) {
    renderEvents(byId('events'), events.filter(event => !filter.value || event.category === filter.value),
        "I don't have any recent events yet. I need to do more adventuring.");
    renderEvents(byId('friendEvents'), profile.friendEvents ?? [],
        "I don't have any recent friend events; perhaps I should do more adventuring with them.");
    skillLevels.forEach((level, index) => {
        level.textContent = index === 0 ? profile.totalLevel ?? '—' : profile.skills?.[skills[index - 1]] ?? '—';
    });
    for (const [id, key] of [['profileGender', 'gender'], ['played', 'timePlayed'], ['total', 'totalLevel'], ['xp', 'totalXp']]) {
        byId(id).textContent = profile[key] ?? '—';
    }
    const completed = events.filter(event => event.category === 'quest')
        .map(event => event.title.replace(/^Quest complete: /, ''));
    const quests = profile.quests?.[questTab] ?? (questTab === 'completed' ? [...new Set(completed)] : []);
    renderQuests(quests, resetQuestPage);
    renderFriends(profile.friends ?? [], resetFriendPage);
}

const avatars = [
    {slot: byId('portrait'), type: 'head', alt: 'Player portrait'},
    {slot: byId('figure'), type: 'body', alt: 'Full character portrait'}
];

function refreshAvatars(query) {
    const version = Math.floor(Date.now() / 30000);
    for (const {slot, type, alt} of avatars) {
        const url = '/api/avatar?' + query + '&type=' + type + '&v=' + version;
        if (slot.dataset.url === url) continue;
        slot.dataset.url = url;
        const image = new Image();
        image.alt = alt;
        image.onload = () => {
            if (slot.dataset.url === url) slot.replaceChildren(image);
        };
        image.onerror = () => {
            if (slot.dataset.url === url) slot.replaceChildren();
        };
        image.src = url;
    }
}

async function refresh() {
    if (!player || pendingRefresh) return;
    const request = new AbortController();
    pendingRefresh = request;
    const query = 'player=' + encodeURIComponent(player);
    try {
        const [eventResponse, profileResponse] = await Promise.all([
            fetch('/api/events?' + query, {signal: request.signal}),
            fetch('/api/profile?' + query, {signal: request.signal})
        ]);
        if (!eventResponse.ok) throw new Error('Events unavailable');
        const [newEvents, newProfile] = await Promise.all([
            eventResponse.json(),
            profileResponse.ok ? profileResponse.json() : {}
        ]);
        if (request.signal.aborted) return;
        events = newEvents;
        profile = newProfile;
        refreshAvatars(query);
        render();
        byId('status').textContent = 'Local log service · Updated ' + new Date().toLocaleTimeString();
    } catch {
        if (!request.signal.aborted) byId('status').textContent = 'Local log service unavailable. Retrying…';
    } finally {
        if (pendingRefresh === request) pendingRefresh = undefined;
    }
}

byId('search').onsubmit = event => {
    event.preventDefault();
    player = byId('player').value.trim();
    pendingRefresh?.abort();
    pendingRefresh = undefined;
    events = [];
    profile = {};
    for (const {slot} of avatars) {
        delete slot.dataset.url;
        slot.replaceChildren();
    }
    byId('name').textContent = player || 'Adventurer';
    byId('status').textContent = player ? 'Loading player…' : 'Enter a player name to view their adventures.';
    render(true);
    refresh();
};

filter.onchange = () => render();
byId('tabs').onclick = event => {
    const button = event.target.closest('button[data-tab]');
    if (!button || button.dataset.tab === questTab) return;
    questTab = button.dataset.tab;
    for (const tab of byId('tabs').children) {
        tab.setAttribute('aria-pressed', String(tab === button));
    }
    render(true, false);
};

render();
setInterval(refresh, 5000);
