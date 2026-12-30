package content.region.asgarnia.taverley.quest.wolf_whistle.plugin;

import content.data.Quests;

import core.cache.def.impl.SceneryDefinition;
import core.game.activity.ActivityManager;
import core.game.activity.ActivityPlugin;
import core.game.activity.CutscenePlugin;
import core.game.component.Component;
import core.game.dialogue.Dialogue;
import core.game.global.action.ClimbActionHandler;
import core.game.interaction.OptionHandler;
import core.game.node.Node;
import core.game.node.entity.impl.Projectile;
import core.game.node.entity.npc.NPC;
import core.game.node.entity.player.Player;
import core.game.node.entity.player.link.quest.Quest;
import core.game.node.entity.skill.Skills;
import core.game.node.item.Item;
import core.game.node.scenery.Scenery;
import core.game.system.task.Pulse;
import core.game.world.GameWorld;
import core.game.world.map.Location;
import core.game.world.map.build.DynamicRegion;
import core.game.world.map.path.Pathfinder;
import core.game.world.update.flag.context.Animation;
import core.game.world.update.flag.context.Graphics;
import core.net.packet.PacketRepository;
import core.net.packet.out.Encoders578;
import core.net.packet.out.PacketContext.CameraContext;
import core.net.packet.out.PacketContext.MinimapStateContext;
import core.plugin.ClassScanner;
import core.plugin.Initializable;
import core.plugin.Plugin;
import shared.consts.Animations;
import shared.consts.Items;
import shared.consts.NPCs;
import shared.consts.Vars;

import static core.api.ContentAPIKt.*;

/**
 * Handles the summoning training room.
 * @author Emperor
 * @author 'Vexia
 */
@Initializable
public final class SummoningTrainingRoom extends OptionHandler {
    private static final Item BONES = new Item(Items.WOLF_BONES_2859, 2);
    private static final Item TRAPDOOR_KEY = new Item(Items.TRAPDOOR_KEY_12528);
    private static final Item HOWL_SCROLL = new Item(Items.HOWL_SCROLL_12425);
    private static final Item WOLF_POUCH = new Item(Items.SPIRIT_WOLF_POUCH_12047);

    @Override
    public Plugin<Object> newInstance(Object arg) throws Throwable {
        SceneryDefinition.forId(28675).getHandlers().put("option:open", this);
        SceneryDefinition.forId(28676).getHandlers().put("option:climb-down", this);
        SceneryDefinition.forId(28653).getHandlers().put("option:climb-down", this);
        SceneryDefinition.forId(28572).getHandlers().put("option:climb-up", this);
        SceneryDefinition.forId(28676).getHandlers().put("option:close", this);
        SceneryDefinition.forId(28714).getHandlers().put("option:climb", this);
        SceneryDefinition.forId(28586).getHandlers().put("option:search", this);
        ActivityManager.register(new FluffyCutscene());
        return this;
    }

    @Override
    public boolean handle(final Player player, Node node, String option) {
        Scenery scenery = (Scenery) node;
        Location loc = null;
        Quest quest = player.getQuestRepository().getQuest(Quests.WOLF_WHISTLE.getQuestName());
        int questVal = quest.getStage(player) == 0 ? 0 : quest.getStage(player) > 0 && quest.getStage(player) < 100 ? 5 : 28893;
        switch (option) {
            case "close":
                setVarp(player, Vars.VARP_QUEST_WOLF_WHISTLE_PROGRESS_1178, questVal == 28893 ? 32989 : (1 << 11) + questVal);
                return true;
            case "open":
                if (quest.getStage(player) < 40) {
                    player.getPacketDispatch().sendMessage("The trapdoor appears to be locked.");
                    return true;
                } else if (quest.getStage(player) == 40) {
                    if (player.getAttribute("has-key", false) || player.getInventory().remove(TRAPDOOR_KEY)) {
                        setAttribute(player, "has-key", true);
                        setVarp(player, Vars.VARP_QUEST_WOLF_WHISTLE_PROGRESS_1178, (2 << 11) + questVal, true);
                    } else {
                        player.getPacketDispatch().sendMessage("The trapdoor appears to be locked.");
                        return true;
                    }
                }
                setVarp(player, Vars.VARP_QUEST_WOLF_WHISTLE_PROGRESS_1178, questVal == 28893 ? 28893 : (2 << 11) + questVal);
                return true;
            case "climb-down":
                if (scenery.getId() == 28653) {
                    if (quest.getStage(player) == 50) {
                        final CutscenePlugin plugin = player.getAttribute("in-cutscene", null);
                        if (plugin != null) {
                            plugin.stop(true);
                        } else {
                            ClimbActionHandler.climbLadder(player, scenery, option);
                        }
                    } else {
                        ClimbActionHandler.climbLadder(player, scenery, option);
                    }
                    return true;
                }
                if (!scenery.getLocation().equals(Location.create(2927, 3444, 0))) {
                    return false;
                }
                loc = Location.create(2209, 5348, 0);
                break;
            case "climb":
                if (!scenery.getLocation().equals(Location.create(2209, 5349, 0))) {
                    return false;
                }
                loc = Location.create(2926, 3444, 0);
                break;
            case "climb-up":
                switch (quest.getStage(player)) {
                    case 10:
                    case 50:
                        if (player.getFamiliarManager().hasFamiliar()) {
                            player.getPacketDispatch().sendMessage("You can't bring a familiar up there.");
                            return true;
                        }
                        if (quest.getStage(player) == 50 && (!player.getInventory().containsItem(WOLF_POUCH) || !player.getInventory().containsItem(HOWL_SCROLL))) {
                            player.getDialogueInterpreter().sendDialogues(player, null, "I should bring my spirit wolf pouch and howl scroll", "with me up there.");
                            return true;
                        }
                        ActivityManager.start(player, "fluffy cutscene", false);
                        break;
                    case 100:
                    case 60:
                        ClimbActionHandler.climbLadder(player, (Scenery) node, option);
                        break;
                    default:
                        player.getDialogueInterpreter().sendDialogue("There is a loud crash from upstairs, followed by the tinkling of", "broken glass.");
                        break;
                }
                return true;
            default:
                return false;
        }
        ClimbActionHandler.climb(player, new Animation(Animations.HUMAN_REACHFORLADDER_828), loc);
        return true;
    }

    /**
     * The type Fluffy cutscene.
     * @author 'Vexia
     */
    public static final class FluffyCutscene extends CutscenePlugin {
        /**
         * Instantiates a new Fluffy cutscene.
         */
        public FluffyCutscene() {
            super("fluffy cutscene");
        }

        /**
         * Instantiates a new Fluffy cutscene.
         *
         * @param player the player
         */
        public FluffyCutscene(final Player player) {
            this();
            this.player = player;
        }

        @Override
        public ActivityPlugin newInstance(Player p) throws Throwable {
            return new FluffyCutscene(p);
        }

        @Override
        public void open() {
            player.getDialogueInterpreter().open(392932, this);
            setAttribute(player, "wolf-dial", player.getDialogueInterpreter().getDialogue());
            setAttribute(player, "in-cutscene", this);
            player.lock();
        }

        @Override
        public void end() {
            super.end();
            removeAttribute(player, "in-cutscene");
            removeAttribute(player, "wolf-dial");
            player.getFamiliarManager().dismiss();
        }

        @Override
        public Location getSpawnLocation() {
            return null;
        }

        @Override
        public Location getStartLocation() {
            return base.transform(46, 50, 1);
        }

        @Override
        public void configure() {
            region = DynamicRegion.create(11573);
            setRegionBase();
            registerRegion(region.getId());
        }

        @Override
        public void register() {
            ClassScanner.definePlugin(new FluffyDialogue());
        }

        /**
         * The type Fluffy dialogue.
         * @author 'Vexia
         */
        public static final class FluffyDialogue extends Dialogue {
            private static final Animation SCARED_ANIMATION = new Animation(Animations.TERRIFIED_EMOTE_2836);
            private static final Graphics GRAPHICS = new Graphics(shared.consts.Graphics.WOLF_WOLPERTINGER_ELECTRICITY_SPOT_1522);
            private static final Animation SHUDDER_ANIMATION = new Animation(Animations.WOLF_GIANT_WOLPERTINGER_SCARED_8506);
            private static final Animation DEATH_ANIMATION = new Animation(Animations.WOLF_GIANT_WOLPERTINGER_DESUMMONED_8507);
            private CutscenePlugin cutscene;
            private Quest quest;
            private NPC fluffy;
            private NPC wolf;

            /**
             * Instantiates a new Fluffy dialogue.
             */
            public FluffyDialogue() {

            }

            /**
             * Instantiates a new Fluffy dialogue.
             *
             * @param player the player
             */
            public FluffyDialogue(final Player player) {
                super(player);
            }

            @Override
            public Dialogue newInstance(Player player) {
                return new FluffyDialogue(player);
            }

            @Override
            public boolean open(Object... args) {
                cutscene = (CutscenePlugin) args[0];
                quest = player.getQuestRepository().getQuest(Quests.WOLF_WHISTLE.getQuestName());
                fluffy = NPC.create(NPCs.WOLF_GIANT_WOLPERTINGER_6990, cutscene.getBase().transform(41, 52, 1));
                fluffy.init();
                fluffy.faceTemporary(player, 1);
                Location b = cutscene.getBase().transform(42, 50, 0);
                PacketRepository.send(Encoders578.CAMERA_VIEW_PACKET, new CameraContext(player, CameraContext.CameraType.POSITION, b.getX(), b.getY(), 244, 1, 100));
                PacketRepository.send(Encoders578.CAMERA_VIEW_PACKET, new CameraContext(player, CameraContext.CameraType.ROTATION, b.getX() + 1, b.getY(), 244, 1, 100));
                switch (quest.getStage(player)) {
                    case 10:
                        player("Come on then little, fluffy...");
                        break;
                    case 50:
                        player("Mustn't look round, bunny will eat me.", "Mustn't look round, bunny will eat me.", "Mustn't look round, bunny will eat me.");
                        break;
                }
                return true;
            }

            /**
             * Advances the tutorial once the spirit wolf has actually spawned.
             */
            public void onWolfSummoned() {
                if (quest.getStage(player) != 50 || (stage != -5 && stage != 6) || wolf != null) {
                    return;
                }
                if (player.getFamiliarManager().getFamiliar() == null) return;
                close();
                stage = 6;
                handle(0, 0);
            }

            /**
             * Handles the tutorial Howl without consuming normal familiar resources twice.
             */
            public boolean executeHowl() {
                if (quest.getStage(player) != 50 || stage != 7 || wolf == null || fluffy == null ||
                        player.getFamiliarManager().getFamiliar() != wolf ||
                        player.getAttribute("in-cutscene", null) != cutscene) return false;
                if (!player.getInventory().remove(HOWL_SCROLL)) {
                    player.getPacketDispatch().sendMessage("You do not have enough scrolls left to do this special move.");
                    return false;
                }
                stage = -7;
                handle(0, 0);
                return true;
            }

            @Override
            public boolean handle(int interfaceId, int buttonId) {
                switch (quest.getStage(player)) {
                    case 10:
                        switch (stage) {
                            case 0:
                                close();
                                GameWorld.getPulser().submit(new Pulse(1, player, fluffy) {
                                    int counter = 0;

                                    @Override
                                    public boolean pulse() {
                                        switch (++counter) {
                                            case 2:
                                                player.face(fluffy);
                                                break;
                                            case 5:
                                                player("Gigantic...");
                                                stage = 1;
                                                return true;
                                        }
                                        return false;
                                    }

                                });
                                break;
                            case 1:
                                player("scary-looking...");
                                stage = 2;
                                break;
                            case 2:
                                player("razor-fanged...");
                                stage = 3;
                                break;
                            case 3:
                                player("bunny...");
                                stage = 4;
                                break;
                            case 4:
                                close();
                                int x = player.getLocation().getX() + 1;
                                int y = player.getLocation().getY() - 1;
                                int height = 300;
                                PacketRepository.send(Encoders578.CAMERA_VIEW_PACKET, new CameraContext(player, CameraContext.CameraType.POSITION, x, y, height, 1, 100));
                                PacketRepository.send(Encoders578.CAMERA_VIEW_PACKET, new CameraContext(player, CameraContext.CameraType.ROTATION, fluffy.getLocation().getX(), fluffy.getLocation().getY(), 100, 1, 100));
                                player.faceLocation(cutscene.getBase().transform(44, 50, 1));
                                GameWorld.getPulser().submit(new Pulse(1, player, fluffy) {
                                    int counter = 0;

                                    @Override
                                    public boolean pulse() {
                                        switch (++counter) {
                                            case 3:
                                                fluffy.sendChat("Mrooowr?");
                                                break;
                                            case 6:
                                                player("What is that thing?");
                                                stage = 5;
                                                return true;
                                        }
                                        return false;
                                    }

                                });
                                break;
                            case 5:
                                player("Maybe, if I leave quitely, it won't notice me.");
                                stage = 6;
                                break;
                            case 6:
                                close();
                                GameWorld.getPulser().submit(new Pulse(1, player, fluffy) {
                                    int counter = 0;

                                    @Override
                                    public boolean pulse() {
                                        switch (++counter) {
                                            case 2:
                                                Pathfinder.find(fluffy, cutscene.getBase().transform(41, 51, 1)).walk(fluffy);
                                                break;
                                            case 4:
                                                fluffy.face(player);
                                                fluffy.graphics(GRAPHICS);
                                                break;
                                            case 5:
                                                fluffy.sendChat("Raaaarw!");
                                                break;
                                            case 8:
                                                int x = player.getLocation().getX() - 4;
                                                int y = player.getLocation().getY();
                                                int height = 270;
                                                PacketRepository.send(Encoders578.CAMERA_VIEW_PACKET, new CameraContext(player, CameraContext.CameraType.POSITION, x, y, height, 1, 100));
                                                PacketRepository.send(Encoders578.CAMERA_VIEW_PACKET, new CameraContext(player, CameraContext.CameraType.ROTATION, x + 1, y, height, 1, 100));
                                                interpreter.sendDialogue("A chilling, unnatural fear envelops you!");
                                                stage = 7;
                                                return true;
                                        }
                                        return false;
                                    }

                                });
                                break;
                            case 7:
                                player("It's coming to get me!");
                                player.animate(SCARED_ANIMATION);
                                player.sendChat("It's coming to get me!");
                                stage = 8;
                                break;
                            case 8:
                                end();
                                GameWorld.getPulser().submit(new Pulse(2) {
                                    @Override
                                    public boolean pulse() {
                                        player.animate(Animation.create(Animations.HUMAN_PICKUPFLOOR_827));
                                        return true;
                                    }

                                });
                                cutscene.stop(true);
                                quest.setStage(player, 20);
                                break;
                        }
                        break;
                    case 50:
                        switch (stage) {
                            case 0:
                                fluffy.faceLocation(cutscene.getBase().transform(40, 53, 1));
                                player("Okay, I have the spirit wolf pouch, so it can't hurt me...");
                                stage = 1;
                                break;
                            case 1:
                                player("...I hope.");
                                stage = 2;
                                break;
                            case 2:
                                int x = player.getLocation().getX() + 1;
                                int y = player.getLocation().getY() - 1;
                                int height = 300;
                                PacketRepository.send(Encoders578.CAMERA_VIEW_PACKET, new CameraContext(player, CameraContext.CameraType.POSITION, x, y, height, 1, 100));
                                PacketRepository.send(Encoders578.CAMERA_VIEW_PACKET, new CameraContext(player, CameraContext.CameraType.ROTATION, fluffy.getLocation().getX(), fluffy.getLocation().getY(), 100, 1, 100));
                                player.faceLocation(cutscene.getBase().transform(44, 50, 1));
                                close();
                                player("Oh, good. It's too busy gnawing to notice me.");
                                stage = 3;
                                break;
                            case 3:
                                fluffy.faceTemporary(player, 1);
                                fluffy.sendChat("Raaaarw!");
                                player("I spoke too soon!");
                                stage = 4;
                                break;
                            case 4:
                                player("I'll use the spirit wolf pouch. I hope this works.");
                                stage = 5;
                                break;
                            case 5:
                                PacketRepository.send(Encoders578.CAMERA_VIEW_PACKET, new CameraContext(player, CameraContext.CameraType.RESET, 1000, 13, 0, 1, 100));
                                PacketRepository.send(Encoders578.MINIMAP_STATE, new MinimapStateContext(player, 0));
                                player.unlock();
                                player.getLocks().lockMovement(10000000);
                                player.getInterfaceManager().openTab(new Component(149));
                                stage = -5;
                                break;
                            case -5:
                                setAttribute(player, "in-cutscene", cutscene);
                                close();
                                stage = 6;
                                break;
                            case 6:
                                if (wolf != null || !player.getFamiliarManager().hasFamiliar()) break;
                                wolf = player.getFamiliarManager().getFamiliar();
                                stage = -6;
                                Location l = cutscene.getBase().transform(46, 50, 0);
                                x = l.getX() + 1;
                                y = l.getY() - 2;
                                height = 440;
                                player.lock();
                                player.getLocks().lockMovement(100000);
                                PacketRepository.send(Encoders578.CAMERA_VIEW_PACKET, new CameraContext(player, CameraContext.CameraType.POSITION, x, y, height, 1, 95));
                                PacketRepository.send(Encoders578.CAMERA_VIEW_PACKET, new CameraContext(player, CameraContext.CameraType.ROTATION, fluffy.getLocation().getX(), fluffy.getLocation().getY(), 100, 1, 95));
                                GameWorld.getPulser().submit(new Pulse(1, player, fluffy) {
                                    int counter;

                                    @Override
                                    public boolean pulse() {
                                        switch (++counter) {
                                            case 1:
                                                wolf.sendChat("Grrrrrrrrrrrrrrrr...");
                                                break;
                                            case 2:
                                                fluffy.sendChat("Whiiiiiine!");
                                                break;
                                            case 4:
                                                player("Get that thing!");
                                                stage = 7;
                                                player.unlock();
                                                player.getLocks().lockMovement(100000);
                                                return true;
                                        }
                                        return false;
                                    }
                                });
                                break;
                            case 7:
                                close();
                                break;
                            case -7:
                                player.getLocks().lockMovement(1000000);
                                player.lock();
                                close();
                                fluffy.animate(SHUDDER_ANIMATION);
                                {
                                    player.getDialogueInterpreter().setDialogue(this);
                                    stage = -8;
                                    GameWorld.getPulser().submit(new Pulse(1, player, fluffy, wolf) {
                                        int counter;

                                        @Override
                                        public boolean pulse() {
                                            switch (++counter) {
                                                case 2:
                                                    wolf.animate(Animation.create(Animations.LORE_WOLF_SPECIAL_8293));
                                                    Projectile.magic(wolf, fluffy, 1333, 40, 36, 50, 5).send();
                                                    player.getSkills().updateLevel(Skills.SUMMONING, -2, 0);
                                                    break;
                                                case 5:
                                                    fluffy.animate(DEATH_ANIMATION);
                                                    break;
                                                case 12:
                                                    fluffy.clear();
                                                    wolf.face(player);
                                                    player.face(player);
                                                    player("Well, that certainly seems to have got rid of the giant", "wolpertinger.");
                                                    stage = 8;
                                                    player.getDialogueInterpreter().setDialogue(FluffyDialogue.this);
                                                    player.getDialogueInterpreter().getDialogue().setStage(8);
                                                    return true;
                                            }
                                            return false;
                                        }

                                    });
                                }
                                break;
                            case 8:
                                player("Come on, let's go tell Pikkupstix.");
                                stage = 9;
                                break;
                            case 9:
                                wolf.clear();
                                player("They both vanished! I'm sure Pikkupstix will be able to", "explain this to me.");
                                stage = 10;
                                break;
                            case 10:
                                end();
                                quest.setStage(player, 60);
                                cutscene.stop(true);
                                break;
                        }
                        break;
                }
                return true;
            }

            @Override
            public boolean close() {
                return super.close();
            }

            @Override
            public void end() {
                super.end();
                if (player.getFamiliarManager().hasFamiliar()) {
                    player.getFamiliarManager().getFamiliar().dismiss();
                }
            }

            @Override
            public int[] getIds() {
                return new int[]{392932};
            }

        }
    }
}
