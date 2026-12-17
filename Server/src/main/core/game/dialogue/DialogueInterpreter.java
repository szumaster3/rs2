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
 * Handles the dialogues.
 *
 * @author Emperor
 */
@PluginManifest(type = PluginType.DIALOGUE)
public final class DialogueInterpreter {
    public static final String DEFAULT_OPTION_TITLE = "Select an Option";
    private static final Map<Integer, Dialogue> PLUGINS = new HashMap<>();
    static final Pattern GENDERED_SUBSTITUTION = Pattern.compile("@g\\[([^,]*),([^\\]]*)\\]");

    public ArrayList<Topic<?>> activeTopics = new ArrayList<>();
    private final List<DialogueAction> actions = new ArrayList<>(10);
    private final Player player;
    private Dialogue dialogue;
    private int key;

    public DialogueInterpreter(Player player) {
        this.player = player;
    }

    public void setDialogue(Dialogue dialogue) {
        this.dialogue = dialogue;
    }

    public boolean open(String dialogueType, Object... args) {
        return open(getDialogueKey(dialogueType), args);
    }

    public boolean open(int dialogueKey, Object... args) {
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
        dialogue = opening;
        if (opening == null || !opening.open(args)) {
            if (dialogue == opening) dialogue = null;
            return false;
        }

        // Opening a dialogue can close it or replace it with another dialogue.
        if (dialogue == opening) player.dispatch(new DialogueOpenEvent(opening));
        return true;
    }

    public void open(DialogueFile file, Object... args) {
        actions.clear();
        activeTopics.clear();
        dialogue = new EmptyDialogue(player, file);
        dialogue.open(args);
    }

    public void handle(int componentId, int buttonId) {
        player.setAttribute("chatbox-buttonid",buttonId);
        if((player.getDialogueInterpreter().getDialogue().file != null && player.getDialogueInterpreter().getDialogue().file.getCurrentStage() == END_DIALOGUE) || player.getDialogueInterpreter().getDialogue().stage == END_DIALOGUE){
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
                sendDialogues(player, topic.getExpr(), topic.getText());

            if(topic.getToStage() instanceof DialogueFile) {
                DialogueFile topicFile = (DialogueFile) topic.getToStage();
                dialogue.loadFile(topicFile);
            } else if(topic.getToStage() instanceof Integer) {
                int stage = (Integer) topic.getToStage();
                if (file == null) dialogue.stage = stage;
                else file.setStage(stage);
            }
            activeTopics.clear();

            if (topic.getSkipPlayer())
                handle(componentId, buttonId);
            return;
        }

        if(file != null){
            player.dispatch(new DialogueOptionSelectionEvent(file, file.getStage(), buttonId - 1));
            file.handle(componentId,buttonId - 1);
        } else {
            player.dispatch(new DialogueOptionSelectionEvent(dialogue, dialogue.stage, buttonId - 1));
            dialogue.handle(componentId, buttonId - 1);
        }
    }

    /** Release the previous dialogue after a protected standalone instruction replaces it. */
    public void detachTutorialDialogue() {
        if (!player.getInterfaceManager().isProtectedTutorialInstruction()) return;
        Dialogue previous = dialogue;
        dialogue = null;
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
            dialogue = null;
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

    public static void add(int id, Dialogue plugin) {
        if (PLUGINS.containsKey(id)) {
            throw new IllegalArgumentException("dialogue " + (id & 0xFFFF) + " is already in use - [old="
                    + PLUGINS.get(id).getClass().getSimpleName() + ", new=" + plugin.getClass().getSimpleName() + "]!");
        }
        PLUGINS.put(id, plugin);
    }

    public Component sendDialogue(String... messages) {
        if (messages.length < 1 || messages.length > 5) return null;
        int interfaceId = 209 + messages.length;
        player.getInterfaceManager().openChatbox(interfaceId);
        for (int i = 0; i < messages.length; i++) {
            player.getPacketDispatch().sendString(messages[i], interfaceId, i + 1);
        }
        return player.getInterfaceManager().chatbox;
    }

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
                        || player.getInterfaceManager().chatbox != chatbox || !location.equals(player.getLocation())) return true;
                sendDialogue(messages);
                return true;
            }
        });
        return player.getInterfaceManager().chatbox;
    }

    public Component sendDialogues(String... messages) {
        return sendDialogue(messages);
    }

    public Component sendPlainMessage(boolean hideContinue, String... messages) {
        Component component = sendDialogue(messages);
        if (component == null) return null;
        player.getPacketDispatch().sendInterfaceConfig(component.id, messages.length + 1, hideContinue);
        return component;
    }

    public Component sendDestroyItem(int id, String message) {
        if (message == null) {
            message = ItemDefinition.forId(id).getConfiguration(
                    ItemConfigParser.DESTROY_MESSAGE, "Are you sure you want to destroy this object?");
        }
        player.getInterfaceManager().openChatbox(Components.CONFIRM_DESTROY_94);
        player.getPacketDispatch().sendString(message, Components.CONFIRM_DESTROY_94, 7);
        player.getPacketDispatch().sendString(ItemDefinition.forId(id).getName(), Components.CONFIRM_DESTROY_94, 8);
        player.getPacketDispatch().sendItemOnInterface(id, 1, Components.CONFIRM_DESTROY_94, 9);
        return player.getInterfaceManager().chatbox;
    }

    public Component sendPlaneMessageWithBlueTitle(String title, String... messages) {
        player.getInterfaceManager().openChatbox(Components.TUTORIAL_TEXT_372);
        player.getPacketDispatch().sendString(title, Components.TUTORIAL_TEXT_372, 0);
        for (int i = 0; i < 6; i++) {
            player.getPacketDispatch().sendString(i < messages.length ? messages[i] : "", Components.TUTORIAL_TEXT_372, i + 1);
        }
        return player.getInterfaceManager().chatbox;
    }

    public Component sendScrollMessageWithBlueTitle(String title, String... messages) {
        player.getInterfaceManager().openChatbox(Components.TUTORIAL_TEXT2_421);
        player.getPacketDispatch().sendString(title, Components.TUTORIAL_TEXT2_421, 1);
        for (int i = 0; i < 11; i++) {
            player.getPacketDispatch().sendString(i < messages.length ? messages[i] : "", Components.TUTORIAL_TEXT2_421, i + 2);
        }
        return player.getInterfaceManager().chatbox;
    }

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

    public Component sendItemMessage(Item item, String... messages) {
        return sendItemMessage(item.getId(), messages);
    }

    public Component sendDoubleItemMessage(int first, int second, String message) {
        player.getInterfaceManager().openChatbox(Components.DOUBLEOBJBOX_131);
        player.getPacketDispatch().sendString(message, Components.DOUBLEOBJBOX_131, 1);
        player.getPacketDispatch().sendItemOnInterface(first, 1, Components.DOUBLEOBJBOX_131, 0);
        player.getPacketDispatch().sendItemOnInterface(second, 1, Components.DOUBLEOBJBOX_131, 2);
        return player.getInterfaceManager().chatbox;
    }

    public Component sendDoubleItemMessage(int first, int second, String... message) {
        return sendDoubleItemMessage(new Item(first), new Item(second), message);
    }

    public Component sendDoubleItemMessage(Item first, Item second, String... messages) {
        int interfaceId = 240 + messages.length;
        var dispatch = player.getPacketDispatch();
        var manager = player.getInterfaceManager();

        dispatch.sendString("", interfaceId, 3);

        for (int i = 0; i < messages.length; i++) {
            dispatch.sendString(messages[i], interfaceId, 4 + i);
        }

        Item[] items = {first, second};

        for (int i = 0; i < items.length; i++) {
            Item item = items[i];
            ItemDefinition def = ItemDefinition.forId(item.getId());
            int child = i + 1;

            dispatch.sendInterfaceConfig(interfaceId, child, false);
            dispatch.sendItemOnInterface(item.getId(), item.getAmount(), interfaceId, child);
            dispatch.sendAngleOnInterface(interfaceId, child,
                    (int) (def.getZoom2d() / 1.5),
                    def.getXAngle2d(),
                    def.getYAngle2d()
            );
            dispatch.sendRepositionOnInterface(interfaceId, child,
                    40 + i * 20, 40 + i * 25);
        }

        manager.openChatbox(interfaceId);
        return manager.chatbox;
    }

    public Component sendDoubleItemMessage(Item first, Item second, String message) {
        return sendDoubleItemMessage(first.getId(), second.getId(), message);
    }

    public Component sendDialogues(Entity entity, FaceAnim expression, String... messages) {
        return sendDialogues(entity, expression == null ? -1 : expression.getAnimationId(), messages);
    }

    public Component sendDialogues(Entity entity, int expression, String... messages) {
        int npcId = entity instanceof Player ? -1 : ((NPC) entity).getShownNPC(player).getId();
        return sendDialogues(npcId, expression, false, messages);
    }

    public Component sendDialogues(int npcId, FaceAnim expression, boolean hide, String... messages) {
        return sendDialogues(npcId, expression == null ? -1 : expression.getAnimationId(), hide, messages);
    }

    public Component sendDialogues(Entity entity, FaceAnim expression, boolean hide, String... messages) {
        return sendDialogues(entity, expression == null ? -1 : expression.getAnimationId(), hide, messages);
    }

    public Component sendDialogues(Entity entity, int expression, boolean hide, String... messages) {
        int npcId = entity instanceof Player ? -1 : ((NPC) entity).getShownNPC(player).getId();
        return sendDialogues(npcId, expression, hide, messages);
    }

    public Component sendDialogues(int npcId, FaceAnim expression, String... messages) {
        return sendDialogues(npcId, expression == null ? -1 : expression.getAnimationId(), false, messages);
    }

    public Component sendDialogues(int ticks, int npcId, FaceAnim expression, String... messages) {
        return sendDialogues(ticks, npcId, expression == null ? -1 : expression.getAnimationId(), false, messages);
    }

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

    public Component sendDialogues(int npcId, int expression, String... messages) {
        return sendDialogues(npcId, expression, false, messages);
    }

    public Component sendDialogues(int npcId, int expression, boolean hide, String... messages) {
        if (messages.length < 1 || messages.length > 4) {
            log(this.getClass(), Log.ERR, "Invalid amount of messages: " + messages.length);
            return null;
        }

        boolean npc = npcId > -1;
        int interfaceId = (npc ? 240 : 63) + messages.length + (hide ? 4 : 0);
        if (expression == -1) expression = FaceAnim.HALF_GUILTY.getAnimationId();

        player.getInterfaceManager().openChatbox(interfaceId);
        player.getPacketDispatch().sendAnimationInterface(expression, interfaceId, 2);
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

    public Component sendDialogues(int ticks, int npcId, int expression, boolean hide, String... messages) {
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
                        || player.getInterfaceManager().chatbox != chatbox || !location.equals(player.getLocation())) return true;
                sendDialogues(npcId, expression, hide, messages);
                return true;
            }
        });
        return player.getInterfaceManager().chatbox;
    }

    public Component sendOptions(Object title, String... options) {
        if (options.length < 2 || options.length > 5) return null;
        int interfaceId = 224 + 2 * options.length;
        player.getInterfaceManager().openChatbox(interfaceId);
        String header = title == null ? "Select an Option" : title.toString();
        player.getPacketDispatch().sendString(header, interfaceId, 1);
        setTitle(player, options.length);
        for (int i = 0; i < options.length; i++) {
            player.getPacketDispatch().sendString(options[i], interfaceId, i + 2);
        }
        return player.getInterfaceManager().chatbox;
    }

    public void sendInput(boolean string, Object... objects) {
        player.getPacketDispatch().sendRunScript(string ? 109 : 108, "s", objects);
    }

    public void sendLongInput(Object... objects) {
        player.getPacketDispatch().sendRunScript(110, "s", objects);
    }

    public void sendMessageInput(String receiver) {
        player.getPacketDispatch().sendRunScript(107, "s", receiver);
    }

    public static boolean contains(int id) {
        return PLUGINS.containsKey(id);
    }

    public Dialogue getDialogue() {
        return dialogue;
    }

    public static int getDialogueKey(String name) {
        return 1 << 16 | name.hashCode();
    }

    public void addAction(DialogueAction action) {
        actions.add(action);
    }

    public List<DialogueAction> getActions() {
        return actions;
    }
}
