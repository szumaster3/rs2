package core.game.dialogue;

import core.cache.def.impl.ItemDefinition;
import core.cache.def.impl.NPCDefinition;
import core.game.component.Component;
import core.game.event.DialogueCloseEvent;
import core.game.event.DialogueOpenEvent;
import core.game.event.DialogueOptionSelectionEvent;
import core.game.node.entity.Entity;
import core.game.node.entity.npc.NPC;
import core.game.node.entity.player.Player;
import core.game.node.item.Item;
import core.game.system.config.ItemConfigParser;
import core.game.system.task.Pulse;
import core.game.world.GameWorld;
import core.game.world.map.Location;
import core.net.IoSession;
import core.plugin.PluginManifest;
import core.plugin.PluginType;
import core.tools.Log;
import shared.consts.Components;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static core.api.ContentAPIKt.log;
import static core.api.ContentAPIKt.setTitle;
import static core.tools.DialogueHelperKt.END_DIALOGUE;

/**
 * Per-player dialogue controller.
 * <p>
 * Registers {@link Dialogue} plugins, opens and closes the active dialogue,
 * routes chatbox button clicks to it, and builds the chatbox interfaces
 * (NPC/player chat heads, options, plain text, item boxes and tutorial text).
 *
 * @author Emperor
 */
@PluginManifest(type = PluginType.DIALOGUE)
public final class DialogueInterpreter {

    /**
     * Default title shown on option (multi-choice) interfaces.
     */
    public static final String DEFAULT_OPTION_TITLE = "Select an Option";

    /**
     * Registered dialogue plugins, keyed by dialogue key (see {@link #getDialogueKey(String)}).
     */
    private static final Map<Integer, Dialogue> PLUGINS = new HashMap<>();

    /**
     * Matches gendered text such as {@code @g[male,female]}.
     */
    static final Pattern GENDERED_SUBSTITUTION = Pattern.compile("@g\\[([^,]*),([^\\]]*)\\]");

    /**
     * Topics offered by the currently displayed option interface.
     */
    public ArrayList<Topic<?>> activeTopics = new ArrayList<>();

    /**
     * Pending actions attached to the active dialogue.
     */
    private final List<DialogueAction> actions = new ArrayList<>(10);

    /**
     * The player this interpreter belongs to.
     */
    private final Player player;

    /**
     * The currently active dialogue, or {@code null} if none.
     */
    private Dialogue dialogue;

    private NPC.InteractionContext targetContext;

    /**
     * Key of the most recently opened dialogue.
     */
    private int key;

    /**
     * Constructs a new interpreter.
     *
     * @param player the owning player.
     */
    public DialogueInterpreter(Player player) {
        this.player = player;
    }

    /**
     * Sets the active dialogue directly, without opening it.
     *
     * @param dialogue the dialogue to set.
     */
    public void setDialogue(Dialogue dialogue) {
        bindTarget(null);
        this.dialogue = dialogue;
    }

    // Only an explicit NPC argument owns a conversation. A chathead assigned
    // by a quest script need not represent a living NPC in the world.
    private void bindTarget(NPC npc) {
        if (targetContext != null) targetContext.detach(this);
        targetContext = npc == null ? null : npc.getInteractionContext();
        if (targetContext != null) targetContext.attach(this);
    }

    public boolean closeIfInvalid() {
        if (targetContext == null || targetContext.isValid()) return false;
        close();
        return true;
    }

    /**
     * Opens a registered dialogue by its string name.
     *
     * @param dialogueType the dialogue name, resolved through {@link #getDialogueKey(String)}.
     * @param args         the arguments passed to the dialogue, usually the NPC.
     * @return {@code true} if the dialogue was opened.
     */
    public boolean open(String dialogueType, Object... args) {
        return open(getDialogueKey(dialogueType), args);
    }

    /**
     * Opens a registered dialogue by key. If the first argument is an NPC, it is
     * bound to the player and stopped (walking and pulses are cleared) for the duration.
     *
     * @param dialogueKey the dialogue key (usually an NPC id).
     * @param args        the arguments passed to the dialogue.
     * @return {@code true} if a plugin was found and opened successfully.
     */
    public boolean open(int dialogueKey, Object... args) {
        NPC target = args.length > 0 && args[0] instanceof NPC ? (NPC) args[0] : null;
        if (target != null && !target.canInteract()) {
            player.sendMessage("You can't do that right now.");
            return false;
        }
        key = dialogueKey;

        if (args.length > 0 && args[0] instanceof NPC) {
            NPC npc = (NPC) args[0];
            npc.setDialoguePlayer(player);
            try {
                npc.getWalkingQueue().reset();
                npc.getPulseManager().clear();
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else if (args.length == 0) {
            args = new Object[]{dialogueKey};
        }

        Dialogue plugin = PLUGINS.get(dialogueKey);
        if (plugin == null) return false;

        if (player.isDebug()) {
            player.sendMessage("dialogue opening - " + plugin.getClass().getSimpleName() + ", key=" + dialogueKey);
        }

        actions.clear();
        activeTopics.clear();
        Dialogue opening = plugin.newInstance(player);
        bindTarget(target);
        dialogue = opening;
        if (opening == null || !opening.open(args)) {
            if (dialogue == opening) setDialogue(null);
            return false;
        }

        // Opening a dialogue can close it or replace it with another dialogue.
        if (dialogue == opening) player.dispatch(new DialogueOpenEvent(opening));
        return true;
    }

    /**
     * Opens a {@link DialogueFile} wrapped in an {@link EmptyDialogue}.
     *
     * @param file the dialogue file to run.
     * @param args the arguments passed to the dialogue.
     */
    public void open(DialogueFile file, Object... args) {
        NPC target = args.length > 0 && args[0] instanceof NPC ? (NPC) args[0] : null;
        if (target != null && !target.canInteract()) {
            player.sendMessage("You can't do that right now.");
            return;
        }
        bindTarget(target);
        actions.clear();
        activeTopics.clear();
        dialogue = new EmptyDialogue(player, file);
        dialogue.open(args);
    }

    /**
     * Handles a chatbox button click. Closes the chatbox if the dialogue has reached
     * {@code END_DIALOGUE}, resolves topic selections, otherwise forwards the click
     * to the active dialogue or file.
     *
     * @param componentId the interface id the click came from.
     * @param buttonId    the clicked button (option buttons start at 2).
     */
    public void handle(int componentId, int buttonId) {
        if (dialogue == null || closeIfInvalid()) return;
        player.setAttribute("chatbox-buttonid", buttonId);
        if ((player.getDialogueInterpreter().getDialogue().file != null && player.getDialogueInterpreter().getDialogue().file.getCurrentStage() == END_DIALOGUE) || player.getDialogueInterpreter().getDialogue().stage == END_DIALOGUE) {
            player.getInterfaceManager().closeChatbox();
            player.getInterfaceManager().openChatbox(Components.CHATDEFAULT_137);
            player.getDialogueInterpreter().dialogue.finished = true;
            close();
            return;
        }

        DialogueFile file = dialogue.file;
        if (!activeTopics.isEmpty() && buttonId >= 2) {
            Topic<?> topic = activeTopics.get(buttonId - 2);

            if (!topic.getSkipPlayer())
                sendDialogues(player, topic.getChathead(), topic.getText());

            if (topic.getToStage() instanceof DialogueFile) {
                DialogueFile topicFile = (DialogueFile) topic.getToStage();
                dialogue.loadFile(topicFile);
            } else if (topic.getToStage() instanceof Integer) {
                int stage = (Integer) topic.getToStage();
                if (file == null) dialogue.stage = stage;
                else file.setStage(stage);
            }
            activeTopics.clear();

            if (topic.getSkipPlayer())
                handle(componentId, buttonId);
            return;
        }

        if (file != null) {
            player.dispatch(new DialogueOptionSelectionEvent(file, file.getStage(), buttonId - 1));
            file.handle(componentId, buttonId - 1);
        } else {
            player.dispatch(new DialogueOptionSelectionEvent(dialogue, dialogue.stage, buttonId - 1));
            dialogue.handle(componentId, buttonId - 1);
        }
    }

    /**
     * Release the previous dialogue after a protected standalone instruction replaces it.
     * Used by Tutorial Island, where instruction text must not be closed by normal dialogue flow.
     */
    public void detachTutorialDialogue() {
        if (!player.getInterfaceManager().isProtectedTutorialInstruction()) return;
        Dialogue previous = dialogue;
        setDialogue(null);
        actions.clear();
        activeTopics.clear();
        if (previous != null) {
            previous.finished = true;
            if (previous.npc != null && previous.npc.getDialoguePlayer() == player) {
                previous.npc.setDialoguePlayer(null);
            }
            player.dispatch(new DialogueCloseEvent(previous));
        }
    }

    /**
     * Closes the active dialogue and its chatbox, then dispatches a {@link DialogueCloseEvent}.
     * The close is aborted if a chatbox close is vetoed, and a replacement dialogue
     * opened by a callback is left untouched.
     *
     * @return {@code true} if no dialogue is active afterwards.
     */
    public boolean close() {
        Dialogue closing = dialogue;
        if (closing != null) {
            if (player.getInterfaceManager().isProtectedTutorialInstruction()) {
                detachTutorialDialogue();
                return dialogue == null;
            }
            if (player.getInterfaceManager().hasChatbox()) {
                player.getInterfaceManager().closeChatbox();
                // Respect vetoes and do not close a replacement opened by a callback.
                if (dialogue != closing) return dialogue == null && !player.getInterfaceManager().hasChatbox();
                if (player.getInterfaceManager().hasChatbox()) return false;
            }
            setDialogue(null);
            actions.clear();
            activeTopics.clear();
            closing.close();
            player.dispatch(new DialogueCloseEvent(closing));
        } else {
            actions.clear();
            activeTopics.clear();
        }
        return dialogue == null;
    }

    /**
     * Registers a dialogue plugin.
     *
     * @param id     the dialogue key (usually an NPC id).
     * @param plugin the dialogue plugin.
     * @throws IllegalArgumentException if the key is already registered.
     */
    public static void add(int id, Dialogue plugin) {
        if (PLUGINS.containsKey(id)) {
            throw new IllegalArgumentException("dialogue " + (id & 0xFFFF) + " is already in use - [old="
                    + PLUGINS.get(id).getClass().getSimpleName() + ", new=" + plugin.getClass().getSimpleName() + "]!");
        }
        PLUGINS.put(id, plugin);
    }

    /**
     * Sends a plain text dialogue (1-5 lines, no chat head).
     *
     * @param messages the lines to display.
     * @return the opened chatbox component, or {@code null} if the line count is invalid.
     */
    public Component sendDialogue(String... messages) {
        if (messages.length < 1 || messages.length > 5) return null;
        int interfaceId = 209 + messages.length;
        player.getInterfaceManager().openChatbox(interfaceId);
        for (int i = 0; i < messages.length; i++) {
            player.getPacketDispatch().sendString(messages[i], interfaceId, i + 1);
        }
        return player.getInterfaceManager().chatbox;
    }

    /**
     * Sends a plain text dialogue after a delay. The send is cancelled if the session,
     * dialogue, chatbox or player location changes before the delay ends.
     *
     * @param ticks    the delay in game ticks.
     * @param messages the lines to display.
     * @return the current chatbox component.
     */
    public Component sendDialogue(int ticks, String... messages) {
        Dialogue owner = dialogue;
        DialogueFile ownerFile = owner == null ? null : owner.file;
        Component chatbox = player.getInterfaceManager().chatbox;
        IoSession session = player.getSession();
        Location location = Location.create(player.getLocation());
        GameWorld.getPulser().submit(new Pulse(ticks, player) {
            @Override
            public boolean pulse() {
                if (player.getSession() != session || (session != null && !session.isActive())
                        || dialogue != owner || (owner != null && owner.file != ownerFile)
                        || player.getInterfaceManager().chatbox != chatbox || !location.equals(player.getLocation()))
                    return true;
                sendDialogue(messages);
                return true;
            }
        });
        return player.getInterfaceManager().chatbox;
    }

    /**
     * Alias of {@link #sendDialogue(String...)}.
     *
     * @param messages the lines to display.
     * @return the opened chatbox component.
     */
    public Component sendDialogues(String... messages) {
        return sendDialogue(messages);
    }

    /**
     * Sends a plain message and optionally hides its "Click here to continue" line.
     *
     * @param hideContinue whether to hide the continue prompt.
     * @param messages     the lines to display.
     * @return the opened chatbox component, or {@code null} if it could not be opened.
     */
    public Component sendPlainMessage(boolean hideContinue, String... messages) {
        Component component = sendDialogue(messages);
        if (component == null) return null;
        player.getPacketDispatch().sendInterfaceConfig(component.id, messages.length + 1, hideContinue);
        return component;
    }

    /**
     * Sends the item destroy confirmation (interface 94). The warning text comes from the
     * item's {@link ItemConfigParser#DESTROY_MESSAGE} and long text is split in half.
     *
     * @param id      the item id.
     * @param message unused, kept for API compatibility.
     * @return the opened chatbox component.
     */
    public Component sendDestroyItem(int id, String message) {
        String text = ItemDefinition.forId(id).getConfiguration(ItemConfigParser.DESTROY_MESSAGE, "Are you sure you want to destroy this object?");
        if (text.length() > 200) {
            String[] words = text.split(" ");
            StringBuilder sb = new StringBuilder(words[0]);
            for (int i = 1; i < words.length; i++) {
                if (i == (words.length / 2)) {
                    sb.append("<br>");
                } else {
                    sb.append(" ");
                }
                sb.append(words[i]);
            }
            text = sb.toString();
        }
        player.getPacketDispatch().sendString(text, 94, 7);
        player.getPacketDispatch().sendString(ItemDefinition.forId(id).getName(), 94, 8);
        player.getPacketDispatch().sendItemOnInterface(id, 1, 94, 9);

        player.getInterfaceManager().openChatbox(94);
        return player.getInterfaceManager().chatbox;
    }

    /**
     * Sends a Tutorial Island style message with a blue title (up to 6 lines).
     *
     * @param title    the blue title.
     * @param messages the body lines.
     * @return the opened chatbox component.
     */
    public Component sendPlaneMessageWithBlueTitle(String title, String... messages) {
        player.getInterfaceManager().openChatbox(Components.TUTORIAL_TEXT_372);
        player.getPacketDispatch().sendString(title, Components.TUTORIAL_TEXT_372, 0);
        for (int i = 0; i < 6; i++) {
            player.getPacketDispatch().sendString(i < messages.length ? messages[i] : "", Components.TUTORIAL_TEXT_372, i + 1);
        }
        return player.getInterfaceManager().chatbox;
    }

    /**
     * Sends a large Tutorial Island style scroll message with a blue title (up to 11 lines).
     *
     * @param title    the blue title.
     * @param messages the body lines.
     * @return the opened chatbox component.
     */
    public Component sendScrollMessageWithBlueTitle(String title, String... messages) {
        player.getInterfaceManager().openChatbox(Components.TUTORIAL_TEXT2_421);
        player.getPacketDispatch().sendString(title, Components.TUTORIAL_TEXT2_421, 1);
        for (int i = 0; i < 11; i++) {
            player.getPacketDispatch().sendString(i < messages.length ? messages[i] : "", Components.TUTORIAL_TEXT2_421, i + 2);
        }
        return player.getInterfaceManager().chatbox;
    }

    /**
     * Sends a message box with an item model beside the text.
     *
     * @param itemId   the item id to display.
     * @param messages the lines, joined with line breaks.
     * @return the opened chatbox component.
     * @throws IllegalArgumentException if messages are empty or the item id is invalid.
     */
    public Component sendItemMessage(int itemId, String... messages) {
        if (messages == null || messages.length == 0) {
            throw new IllegalArgumentException("Messages cannot be null or empty.");
        }
        String combinedMessage = String.join("<br>", messages);
        player.getInterfaceManager().openChatbox(Components.OBJBOX_519);
        player.getPacketDispatch().sendString(combinedMessage, Components.OBJBOX_519, 1);
        if (ItemDefinition.forId(itemId) == null) throw new IllegalArgumentException("Invalid itemId: " + itemId);
        player.getPacketDispatch().sendItemOnInterface(itemId, 1, Components.OBJBOX_519, 0);
        return player.getInterfaceManager().chatbox;
    }

    /**
     * Sends an item message box for the given item.
     *
     * @param item     the item to display.
     * @param messages the lines to display.
     * @return the opened chatbox component.
     * @see #sendItemMessage(int, String...)
     */
    public Component sendItemMessage(Item item, String... messages) {
        return sendItemMessage(item.getId(), messages);
    }

    /**
     * Sends a double item message box with a single line of text.
     *
     * @param first   the left item id.
     * @param second  the right item id.
     * @param message the text to display.
     * @return the opened chatbox component.
     */
    public Component sendDoubleItemMessage(int first, int second, String message) {
        return sendDoubleItemMessage(new Item(first), new Item(second), new String[]{message});
    }

    /**
     * Sends a double item message box.
     *
     * @param first    the left item id.
     * @param second   the right item id.
     * @param messages the lines to display.
     * @return the opened chatbox component.
     */
    public Component sendDoubleItemMessage(int first, int second, String... messages) {
        return sendDoubleItemMessage(new Item(first), new Item(second), messages);
    }

    /**
     * Sends a double item message box (interface 131) with an item on each side of the text.
     *
     * @param first    the left item.
     * @param second   the right item.
     * @param messages the lines, joined with line breaks.
     * @return the opened chatbox component.
     * @throws IllegalArgumentException if messages are empty.
     */
    public Component sendDoubleItemMessage(Item first, Item second, String... messages) {
        if (messages == null || messages.length == 0) {
            throw new IllegalArgumentException("Messages cannot be null or empty.");
        }
        int interfaceId = Components.DOUBLEOBJBOX_131;
        var dispatch = player.getPacketDispatch();
        var manager = player.getInterfaceManager();

        manager.openChatbox(interfaceId);
        dispatch.sendString(String.join("<br>", messages), interfaceId, 1);
        dispatch.sendItemOnInterface(first.getId(), first.getAmount(), interfaceId, 0);
        dispatch.sendItemOnInterface(second.getId(), second.getAmount(), interfaceId, 2);
        return manager.chatbox;
    }

    /**
     * Sends a double item message box with a single line of text.
     *
     * @param first   the left item.
     * @param second  the right item.
     * @param message the text to display.
     * @return the opened chatbox component.
     */
    public Component sendDoubleItemMessage(Item first, Item second, String message) {
        return sendDoubleItemMessage(first, second, new String[]{message});
    }

    /**
     * Sends a chat head dialogue for an entity (NPC or player).
     *
     * @param entity     the speaker.
     * @param chathead the facial animation.
     * @param messages   the lines (1-4).
     * @return the opened chatbox component.
     */
    public Component sendDialogues(Entity entity, Chathead chathead, String... messages) {
        return sendDialogues(entity, chathead == null ? -1 : chathead.getAnimationId(), messages);
    }

    /**
     * Sends a chat head dialogue for an entity using a raw animation id. NPCs are shown
     * as the id they appear as to this player (e.g. varbit/config transformed NPCs).
     *
     * @param entity     the speaker.
     * @param chathead the facial animation id.
     * @param messages   the lines (1-4).
     * @return the opened chatbox component.
     */
    public Component sendDialogues(Entity entity, int chathead, String... messages) {
        int npcId = entity instanceof Player ? -1 : ((NPC) entity).getShownNPC(player).getId();
        return sendDialogues(npcId, chathead, false, messages);
    }

    /**
     * Sends a chat head dialogue for an NPC id, optionally hiding the continue prompt.
     *
     * @param npcId      the NPC id, or -1 for the player.
     * @param chathead   the facial animation.
     * @param hide       whether to hide the continue prompt.
     * @param messages   the lines (1-4).
     * @return the opened chatbox component.
     */
    public Component sendDialogues(int npcId, Chathead chathead, boolean hide, String... messages) {
        return sendDialogues(npcId, chathead == null ? -1 : chathead.getAnimationId(), hide, messages);
    }

    /**
     * Sends a chat head dialogue for an entity, optionally hiding the continue prompt.
     *
     * @param entity     the speaker.
     * @param chathead   the facial animation.
     * @param hide       whether to hide the continue prompt.
     * @param messages   the lines (1-4).
     * @return the opened chatbox component.
     */
    public Component sendDialogues(Entity entity, Chathead chathead, boolean hide, String... messages) {
        return sendDialogues(entity, chathead == null ? -1 : chathead.getAnimationId(), hide, messages);
    }

    /**
     * Sends a chat head dialogue for an entity using a raw animation id, optionally
     * hiding the continue prompt.
     *
     * @param entity     the speaker.
     * @param chathead   the facial animation id.
     * @param hide       whether to hide the continue prompt.
     * @param messages   the lines (1-4).
     * @return the opened chatbox component.
     */
    public Component sendDialogues(Entity entity, int chathead, boolean hide, String... messages) {
        int npcId = entity instanceof Player ? -1 : ((NPC) entity).getShownNPC(player).getId();
        return sendDialogues(npcId, chathead, hide, messages);
    }

    /**
     * Sends a chat head dialogue for an NPC id.
     *
     * @param npcId      the NPC id, or -1 for the player.
     * @param chathead   the facial animation.
     * @param messages   the lines (1-4).
     * @return the opened chatbox component.
     */
    public Component sendDialogues(int npcId, Chathead chathead, String... messages) {
        return sendDialogues(npcId, chathead == null ? -1 : chathead.getAnimationId(), false, messages);
    }

    /**
     * Sends a delayed chat head dialogue for an NPC id.
     *
     * @param ticks      the delay in game ticks.
     * @param npcId      the NPC id, or -1 for the player.
     * @param chathead   the facial animation.
     * @param messages   the lines (1-4).
     * @return the current chatbox component.
     */
    public Component sendDialogues(int ticks, int npcId, Chathead chathead, String... messages) {
        return sendDialogues(ticks, npcId, chathead == null ? -1 : chathead.getAnimationId(), false, messages);
    }

    /**
     * Applies text substitutions to a dialogue line: {@code @name} becomes the player's
     * username and {@code @g[male,female]} is resolved by the player's gender.
     *
     * @param player the player the text is shown to.
     * @param msg    the raw message.
     * @return the substituted message.
     */
    public static String doSubstitutions(Player player, String msg) {
        String input = msg.replace("@name", player.getUsername());
        Matcher matcher = GENDERED_SUBSTITUTION.matcher(input);
        if (!matcher.find()) return input;

        StringBuffer result = new StringBuffer(input.length());
        int group = player.isMale() ? 1 : 2;
        do {
            matcher.appendReplacement(result, Matcher.quoteReplacement(matcher.group(group)));
        } while (matcher.find());
        matcher.appendTail(result);
        return result.toString();
    }

    /**
     * Sends a chat head dialogue for an NPC id using a raw animation id.
     *
     * @param npcId      the NPC id, or -1 for the player.
     * @param chathead   the facial animation id.
     * @param messages   the lines (1-4).
     * @return the opened chatbox component.
     */
    public Component sendDialogues(int npcId, int chathead, String... messages) {
        return sendDialogues(npcId, chathead, false, messages);
    }

    /**
     * Core chat head sender. Picks interface 241-244 (NPC) or 64-67 (player), +4 when the
     * continue prompt is hidden, then fills the head, name and text lines.
     * An chathead of -1 falls back to {@link Chathead#HALF_GUILTY}.
     *
     * @param npcId      the NPC id, or -1 for the player.
     * @param chathead   the facial animation id.
     * @param hide       whether to hide the continue prompt.
     * @param messages   the lines (1-4).
     * @return the opened chatbox component, or {@code null} if the line count is invalid.
     */
    public Component sendDialogues(int npcId, int chathead, boolean hide, String... messages) {
        if (messages.length < 1 || messages.length > 4) {
            log(this.getClass(), Log.ERR, "Invalid amount of messages: " + messages.length);
            return null;
        }

        boolean npc = npcId > -1;
        int interfaceId = (npc ? 240 : 63) + messages.length + (hide ? 4 : 0);
        if (chathead == -1) chathead = Chathead.HALF_GUILTY.getAnimationId();

        player.getInterfaceManager().openChatbox(interfaceId);
        player.getPacketDispatch().sendAnimationInterface(chathead, interfaceId, 2);
        if (npc) {
            player.getPacketDispatch().sendNpcOnInterface(npcId, interfaceId, 2);
            player.getPacketDispatch().sendString(NPCDefinition.forId(npcId).getName(), interfaceId, 3);
        } else {
            player.getPacketDispatch().sendPlayerOnInterface(interfaceId, 2);
            player.getPacketDispatch().sendString(player.getUsername(), interfaceId, 3);
        }
        for (int i = 0; i < messages.length; i++) {
            player.getPacketDispatch().sendString(doSubstitutions(player, messages[i]), interfaceId, i + 4);
        }
        return player.getInterfaceManager().chatbox;
    }

    /**
     * Sends a chat head dialogue after a delay. The send is cancelled if the session,
     * dialogue, chatbox or player location changes before the delay ends.
     *
     * @param ticks      the delay in game ticks.
     * @param npcId      the NPC id, or -1 for the player.
     * @param chathead   the facial animation id.
     * @param hide       whether to hide the continue prompt.
     * @param messages   the lines (1-4).
     * @return the current chatbox component.
     */
    public Component sendDialogues(int ticks, int npcId, int chathead, boolean hide, String... messages) {
        Dialogue owner = dialogue;
        DialogueFile ownerFile = owner == null ? null : owner.file;
        Component chatbox = player.getInterfaceManager().chatbox;
        IoSession session = player.getSession();
        Location location = Location.create(player.getLocation());
        GameWorld.getPulser().submit(new Pulse(ticks, player) {
            @Override
            public boolean pulse() {
                if (player.getSession() != session || (session != null && !session.isActive())
                        || dialogue != owner || (owner != null && owner.file != ownerFile)
                        || player.getInterfaceManager().chatbox != chatbox || !location.equals(player.getLocation()))
                    return true;
                sendDialogues(npcId, chathead, hide, messages);
                return true;
            }
        });
        return player.getInterfaceManager().chatbox;
    }

    /**
     * Sends an option (multi-choice) interface with 2-5 choices.
     *
     * @param title   the header text, or {@code null} for {@link #DEFAULT_OPTION_TITLE}.
     * @param options the option labels.
     * @return the opened chatbox component, or {@code null} if the option count is invalid.
     */
    public Component sendOptions(Object title, String... options) {
        if (options.length < 2 || options.length > 5) return null;
        int interfaceId = 224 + 2 * options.length;
        player.getInterfaceManager().openChatbox(interfaceId);
        String header = title == null ? "Select an Option" : title.toString();
        player.getPacketDispatch().sendString(header, interfaceId, 1);
        setTitle(player, options.length, header);
        for (int i = 0; i < options.length; i++) {
            player.getPacketDispatch().sendString(options[i], interfaceId, i + 2);
        }
        return player.getInterfaceManager().chatbox;
    }

    /**
     * Checks whether a dialogue key is registered.
     *
     * @param id the dialogue key.
     * @return {@code true} if a plugin exists for the key.
     */
    public static boolean contains(int id) {
        return PLUGINS.containsKey(id);
    }

    /**
     * Gets the active dialogue.
     *
     * @return the dialogue, or {@code null} if none is open.
     */
    public Dialogue getDialogue() {
        return dialogue;
    }

    /**
     * Builds a dialogue key from a name. The high bit shifted into bit 16 keeps named
     * keys apart from plain NPC id keys.
     *
     * @param name the dialogue name.
     * @return the dialogue key.
     */
    public static int getDialogueKey(String name) {
        return 1 << 16 | name.hashCode();
    }

    /**
     * Queues an action on the active dialogue.
     *
     * @param action the action to add.
     */
    public void addAction(DialogueAction action) {
        actions.add(action);
    }

    /**
     * Gets the queued dialogue actions.
     *
     * @return the action list.
     */
    public List<DialogueAction> getActions() {
        return actions;
    }
}
