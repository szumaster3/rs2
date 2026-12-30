package content.region.misthalin.draynor.manor.plugin;

import content.global.skill.agility.AgilityHandler;
import core.cache.def.impl.SceneryDefinition;
import core.game.dialogue.Chathead;
import core.game.global.action.ClimbActionHandler;
import core.game.global.action.DoorActionHandler;
import core.game.interaction.OptionHandler;
import core.game.node.Node;
import core.game.node.entity.player.Player;
import core.game.node.item.GroundItemManager;
import core.game.node.item.Item;
import core.game.node.scenery.Scenery;
import core.game.node.scenery.SceneryBuilder;
import core.game.system.task.Pulse;
import core.game.world.GameWorld;
import core.game.world.map.Location;
import core.game.world.map.RegionManager;
import core.game.world.map.path.Pathfinder;
import core.game.world.update.flag.context.Animation;
import core.plugin.Initializable;
import core.plugin.Plugin;
import shared.consts.Animations;
import shared.consts.Items;

import static core.api.ContentAPIKt.sendMessage;

/**
 * The type Draynor manor plugin.
 *
 * @author Vexia
 */
@Initializable
public final class DraynorManorPlugin extends OptionHandler {

    private static final int LEVER = 160;
    private static final int LEVER_ANIMATED = 47406;
    private static final int CANDLE_SCONCE = 47404;

    private static final Animation LEVER_ANIMATION = new Animation(Animations.HUMAN_LEVERDOWN_834);
    private static final Location BASEMENT = new Location(3117, 9753, 0);
    private static final Animation DIG_ANIM = new Animation(Animations.HUMAN_DIG_830);
    private static final Animation SEARCH_ANIM = new Animation(Animations.HUMAN_PICKPOCKET_881);
    private static final Item SPADE = new Item(Items.SPADE_952);
    private static final Item KEY = new Item(Items.GRIMY_KEY_275);

    @Override
    public Plugin<Object> newInstance(Object arg) throws Throwable {
        SceneryDefinition.forId(LEVER).getHandlers().put("option:pull", this);
        SceneryDefinition.forId(LEVER_ANIMATED).getHandlers().put("option:pull", this);
        SceneryDefinition.forId(CANDLE_SCONCE).getHandlers().put("option:search", this);
        SceneryDefinition.forId(131).getHandlers().put("option:open", this);
        SceneryDefinition.forId(133).getHandlers().put("option:climb-down", this);
        SceneryDefinition.forId(47421).getHandlers().put("option:open", this);
        SceneryDefinition.forId(47424).getHandlers().put("option:open", this);
        SceneryDefinition.forId(152).getHandlers().put("option:search", this);
        SceneryDefinition.forId(153).getHandlers().put("option:search", this);
        SceneryDefinition.forId(11498).getHandlers().put("option:climb-up", this);
        SceneryDefinition.forId(37703).getHandlers().put("option:squeeze-through", this);
        return this;
    }

    @Override
    public boolean handle(final Player player, Node node, String option) {
        switch (node.getId()) {
            case 11498:
                ClimbActionHandler.climb(player, null, Location.create(3108, 3366, 1));
                break;

            case LEVER:
            case LEVER_ANIMATED:
            case CANDLE_SCONCE:
                handleBookCase(player, (Scenery) node);
                break;

            case 133:
                ClimbActionHandler.climb(
                        player,
                        new Animation(Animations.HUMAN_PICKUPFLOOR_827),
                        BASEMENT
                );
                break;

            case 47421:
            case 47424:
                if (player.getLocation().getY() >= 3354) {
                    player.getPacketDispatch().sendMessage("The doors won't open.");
                    return true;
                }
                sendMessage(player, "The doors slam shut behind you.", 2);
                DoorActionHandler.handleDoor(player, (Scenery) node);
                return true;

            case 131:
                if (!player.getInventory().containsItem(KEY)) {
                    player.getPacketDispatch().sendMessage("The door is locked.");
                } else {
                    DoorActionHandler.handleAutowalkDoor(player, (Scenery) node);
                }
                break;

            case 152:
                if (!player.getInventory().containsItem(SPADE)) {
                    player.getDialogueInterpreter().sendDialogues(
                            player,
                            Chathead.FURIOUS,
                            "I'm not looking through that with my hands!"
                    );
                    return true;
                }

                player.lock(3);
                player.animate(DIG_ANIM);
                player.getPacketDispatch().sendMessage("You dig through the compost...");

                if (!player.getInventory().containsItem(KEY)) {
                    player.getPacketDispatch().sendMessage("... and find a small key.");
                    if (!player.getInventory().add(KEY)) {
                        GroundItemManager.create(KEY, player);
                    }
                } else {
                    player.getPacketDispatch().sendMessage("... but you find nothing of interest.");
                }
                break;

            case 153:
                player.lock(3);
                player.animate(SEARCH_ANIM);
                player.getDialogueInterpreter().open(3954922);
                break;

            case 37703:
                AgilityHandler.walk(
                        player,
                        0,
                        player.getLocation(),
                        node.getLocation().transform(
                                player.getLocation().getX() <= 3085 ? 1 : 0,
                                0,
                                0
                        ),
                        new Animation(Animations.HUMAN_BANNERTURNONSPOT_1426),
                        0,
                        null,
                        false
                );
                break;
        }
        return true;
    }

    private boolean isLever(int id) {
        return id == LEVER || id == LEVER_ANIMATED;
    }

    private void handleBookCase(final Player player, final Scenery scenery) {
        Location dest;

        if (RegionManager.getObject(Location.create(3097, 3359, 0)) == null
                || RegionManager.getObject(Location.create(3097, 3358, 0)) == null) {
            return;
        }

        if (player.getLocation().getX() > 3096) {
            if (player.getLocation().getY() >= 3359) {
                dest = Location.create(3096, 3359, 0);
            } else {
                dest = Location.create(3096, 3358, 0);
            }
        } else {
            if (!isLever(scenery.getId())) {
                return;
            }

            if (player.getLocation().getY() >= 3359) {
                dest = Location.create(3098, 3359, 0);
            } else {
                dest = Location.create(3098, 3358, 0);
            }
        }

        final Location destination = dest;

        if (isLever(scenery.getId())) {
            GameWorld.getPulser().submit(new Pulse(1, player) {
                int counter = 0;

                @Override
                public boolean pulse() {
                    switch (counter++) {
                        case 1:
                            player.getPacketDispatch().sendMessage("The lever opens the secret door!");
                            player.faceLocation(scenery.getLocation());
                            break;

                        case 2:
                            player.animate(LEVER_ANIMATION);
                            SceneryBuilder.replace(
                                    scenery,
                                    scenery.transform(LEVER_ANIMATED),
                                    6
                            );
                            break;

                        case 3:
                            Pathfinder.find(player, Location.create(3096, 3358, 0)).walk(player);
                            break;

                        case 4:
                            player.faceLocation(destination);
                            break;

                        case 5:
                            SceneryBuilder.remove(
                                    RegionManager.getObject(Location.create(3097, 3359, 0)),
                                    4
                            );
                            SceneryBuilder.remove(
                                    RegionManager.getObject(Location.create(3097, 3358, 0)),
                                    4
                            );
                            break;

                        case 6:
                            AgilityHandler.walk(
                                    player,
                                    -1,
                                    player.getLocation(),
                                    destination,
                                    null,
                                    0.0,
                                    null,
                                    false
                            );
                            return true;
                    }
                    return false;
                }
            });
            return;
        }

        GameWorld.getPulser().submit(new Pulse(1, player) {
            int count = 0;

            @Override
            public boolean pulse() {
                switch (count) {
                    case 0:
                        player.getPacketDispatch().sendMessage("You've found a secret door!");
                        SceneryBuilder.remove(
                                RegionManager.getObject(Location.create(3097, 3359, 0)),
                                4
                        );
                        SceneryBuilder.remove(
                                RegionManager.getObject(Location.create(3097, 3358, 0)),
                                4
                        );
                        break;

                    case 1:
                        AgilityHandler.walk(
                                player,
                                -1,
                                player.getLocation(),
                                destination,
                                null,
                                0.0,
                                null,
                                false
                        );
                        break;
                }
                count++;
                return count == 4;
            }
        });
    }

    @Override
    public Location getDestination(Node node, Node n) {
        if (n instanceof Scenery && isLever(n.getId())) {
            return Location.create(3096, 3357, 0);
        }
        return null;
    }
}