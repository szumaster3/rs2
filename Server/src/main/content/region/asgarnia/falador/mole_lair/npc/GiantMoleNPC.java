package content.region.asgarnia.falador.mole_lair.npc;

import content.data.LightSources;
import core.cache.def.impl.SceneryDefinition;
import core.game.component.Component;
import core.game.component.InterfaceType;
import core.game.global.action.DigAction;
import core.game.global.action.DigSpadeHandler;
import core.game.interaction.OptionHandler;
import core.game.node.Node;
import core.game.node.entity.Entity;
import core.game.node.entity.combat.BattleState;
import core.game.node.entity.combat.CombatStyle;
import core.game.node.entity.combat.DeathTask;
import core.game.node.entity.impl.Animator.Priority;
import core.game.node.entity.impl.Projectile;
import core.game.node.entity.npc.AbstractNPC;
import core.game.node.entity.player.Player;
import core.game.node.entity.player.link.warning.WarningManager;
import core.game.node.entity.player.link.warning.WarningType;
import core.game.node.entity.player.link.diary.DiaryType;
import core.game.node.item.Item;
import core.game.system.task.Pulse;
import core.game.world.GameWorld;
import core.game.world.map.Direction;
import core.game.world.map.Location;
import core.game.world.map.RegionManager;
import core.game.world.map.zone.impl.DarkZone;
import core.game.world.update.flag.context.Animation;
import core.game.world.update.flag.context.Graphics;
import core.net.packet.PacketRepository;
import core.net.packet.out.Encoders578;
import core.net.packet.out.PacketContext.InterfaceContext;
import core.plugin.Initializable;
import core.plugin.Plugin;
import core.tools.RandomFunction;
import shared.consts.*;

import static core.api.ContentAPIKt.playAudio;

/**
 * The Giant mole npc.
 * @author Emperor
 */
@Initializable
public final class GiantMoleNPC extends AbstractNPC {
    private static final Location[] DIG_LOCATIONS = new Location[]{Location.create(1760, 5183, 0), Location.create(1736, 5223, 0), Location.create(1777, 5235, 0), Location.create(1739, 5150, 0), Location.create(1769, 5148, 0), Location.create(1750, 5195, 0), Location.create(1778, 5207, 0), Location.create(1772, 5199, 0), Location.create(1774, 5173, 0), Location.create(1760, 5162, 0), Location.create(1753, 5151, 0), Location.create(1739, 5152, 0)};
    private static final Animation DIG_ANIMATION = new Animation(Animations.STALKER_2022_SPECIAL_ATTACK_3314, Priority.VERY_HIGH);
    private static final Graphics DIG_GRAPHIC = new Graphics(shared.consts.Graphics.STALKER_2022_EMOTE_572);
    private static final Animation DIG_UP_ANIMATION = new Animation(Animations.STALKER_2022_DESPAWN_3315, Priority.VERY_HIGH);
    private static final Graphics DIG_UP_GRAPHIC = new Graphics(shared.consts.Graphics.STALKER_2022_FLINCH_573);
    private static final Graphics DUST_GRAPHIC = new Graphics(shared.consts.Graphics.MOLE_MUD_CLOUD_571);

    private boolean digging;

    /**
     * Instantiates a new Giant mole npc.
     */
    public GiantMoleNPC() {
        super(NPCs.GIANT_MOLE_3340, null);
    }

    /**
     * Instantiates a new Giant mole npc.
     *
     * @param id       the id
     * @param location the location
     */
    public GiantMoleNPC(int id, Location location) {
        super(id, location);
    }

    @Override
    public void init() {
        super.init();
        digging = false;
        super.setWalks(true);
        super.walkRadius = 128;
        setCombatRange(0);
    }

    private void dig() {
        digging = true;
        lock(5);
        getProperties().getCombatPulse().stop();
        getWalkingQueue().reset();
        getLocks().lockMovement(5);
        final Direction dir = Direction.get(RandomFunction.randomize(4));
        faceLocation(getCenterLocation().transform(dir.getStepX() << 2, dir.getStepY() << 2, 0));
        setDirection(dir);
        int index = RandomFunction.randomize(DIG_LOCATIONS.length);
        Location dest = DIG_LOCATIONS[index];
        if (getLocation().withinDistance(dest)) {
            dest = DIG_LOCATIONS[(index + 1) % DIG_LOCATIONS.length];
        }
        final Location destination = dest;
        GameWorld.getPulser().submit(new Pulse(1, this) {
            int count = 0;
            Location hole;

            @Override
            public boolean pulse() {
                if (DeathTask.isDead(GiantMoleNPC.this)) return true;
                if (count == 0) {
                    hole = visualizeDig(destination, true);
                } else if (count == 1) {
                    if (RandomFunction.RANDOM.nextBoolean()) {
                        splatterMud(hole);
                    }
                } else if (count == 3) {
                    getProperties().setTeleportLocation(destination);
                } else if (count == 4) {
                    visualizeDig(destination, false);
                    return true;
                }
                count++;
                return false;
            }

            @Override
            public void stop() {
                super.stop();
                digging = false;
            }
        });
    }

    private void splatterMud(Location hole) {
        for (Player p : RegionManager.getLocalPlayers(getCenterLocation(), (size() >> 1) + 2)) {
            int pane = p.getInterfaceManager().getWindowPaneId();
            if ((pane == Components.TOPLEVEL_548 || pane == Components.TOPLEVEL_FULLSCREEN_746)
                    && p.getInterfaceManager().getOpened() == null) {
                int child = pane == Components.TOPLEVEL_548 ? InterfaceType.VIEWPORT.getFixedChildId() : InterfaceType.VIEWPORT.getResizableChildId();
                Component mud = new Component(226);
                PacketRepository.send(Encoders578.IF_OPENSUB, new InterfaceContext(p, pane, child, mud.id, true));
                GameWorld.getPulser().submit(new Pulse(Animation.create(3320).getDuration(), p) {
                    @Override
                    public boolean pulse() {
                        p.getInterfaceManager().close(mud);
                        return true;
                    }
                });
            }
            LightSources s = LightSources.getActiveLightSource(p);
            if (s == null || s.getOpen()) {
                if (s != null) {
                    p.getPacketDispatch().sendMessage("Your " + s.name() + " seems to have been extinguished by the mud.");
                    int slot = p.getInventory().getSlot(new Item(s.getLitId(), 1));
                    if (slot > -1) {
                        p.getInventory().replace(new Item(s.getFullId()), slot);
                    }
                }
                DarkZone.Companion.checkDarkArea(p);
            }
        }
        for (int i = 0; i < 1 + RandomFunction.randomize(3); i++) {
            Projectile.create(hole, hole.transform(-4 + RandomFunction.randomize(9), -4 + RandomFunction.randomize(9), 0), 570, 0, 5, 45, 70, 5, 11).send();
        }
    }

    private Location visualizeDig(Location destination, boolean underground) {
        Location offset = getCenterLocation();
        if (underground) {
            switch (getDirection()) {
                case NORTH:
                    offset = getLocation().transform(1, size() - 1, 0);
                    break;
                case EAST:
                    offset = getLocation().transform(size() - 1, 1, 0);
                    break;
                case WEST:
                    offset = getLocation().transform(0, 1, 0);
                    break;
                default:
                    offset = getLocation().transform(1, 0, 0);
                    break;
            }
        }
        for (int x = -1; x < 2; x++) {
            for (int y = -1; y < 2; y++) {
                Graphics.send(DUST_GRAPHIC, offset.transform(x, y, 0));
            }
        }
        if (underground) {
            animate(DIG_ANIMATION);
            Graphics.send(DIG_GRAPHIC, offset);
        } else {
            animate(DIG_UP_ANIMATION);
            Graphics.send(DIG_UP_GRAPHIC, offset);
        }
        return offset;
    }

    @Override
    public void onImpact(final Entity entity, BattleState state) {
        if (!digging && !DeathTask.isDead(this) && !getLocks().isInteractionLocked()) {
            if (RandomFunction.randomize(100) < 24 && inCombat() && getSkills().getLifepoints() < 100 && getSkills().getLifepoints() > 5) {
                dig();
                return;
            }
        }
        super.onImpact(entity, state);
    }

    @Override
    public boolean isAttackable(Entity entity, CombatStyle style, boolean message) {
        if (digging) {
            return false;
        }
        return super.isAttackable(entity, style, message);
    }

    @Override
    public Plugin<Object> newInstance(Object arg) throws Throwable {
        DigAction action = new DigAction() {
            @Override
            public void run(Player player) {
                if (!LightSources.hasActiveLightSource(player)) {
                    player.getPacketDispatch().sendMessage("It's going to be dark down there, I should bring a light source.");
                    return;
                }

                WarningManager.trigger(player, WarningType.FALADOR_MOLE_LAIR, () -> {
                    player.getProperties().setTeleportLocation(Location.create(1752, 5237, 0));
                    playAudio(player, Sounds.ROOF_COLLAPSE_1384);
                    player.getPacketDispatch().sendMessage("You seem to have dropped down into a network of mole tunnels.");

                    if (!player.getAchievementDiaryManager().getDiary(DiaryType.FALADOR).isComplete(0, 5)) {
                        player.getAchievementDiaryManager().getDiary(DiaryType.FALADOR).updateTask(player, 0, 5, true);
                    }
                    return null;
                });
            }
        };

        DigSpadeHandler.register(Location.create(3005, 3376, 0), action);
        DigSpadeHandler.register(Location.create(2999, 3375, 0), action);
        DigSpadeHandler.register(Location.create(2996, 3377, 0), action);
        DigSpadeHandler.register(Location.create(2989, 3378, 0), action);
        DigSpadeHandler.register(Location.create(2984, 3387, 0), action);
        DigSpadeHandler.register(Location.create(2987, 3387, 0), action);

        SceneryDefinition.forId(Scenery.ROPE_12230).getHandlers().put("option:climb", new OptionHandler() {
            @Override
            public Plugin<Object> newInstance(Object arg) throws Throwable {
                return this;
            }

            @Override
            public boolean handle(final Player player, Node node, String option) {
                player.animate(Animation.create(Animations.HUMAN_REACHFORLADDER_828));
                player.lock(2);
                GameWorld.getPulser().submit(new Pulse(1, player) {
                    @Override
                    public boolean pulse() {
                        player.getProperties().setTeleportLocation(Location.create(2985, 3316, 0));
                        return true;
                    }
                });
                return true;
            }
        });

        return super.newInstance(arg);
    }

    @Override
    public void finalizeDeath(Entity killer) {
        digging = false;
        super.finalizeDeath(killer);
    }

    @Override
    public AbstractNPC construct(int id, Location location, Object... objects) {
        return new GiantMoleNPC(id, location);
    }

    @Override
    public int[] getIds() {
        return new int[]{NPCs.GIANT_MOLE_3340};
    }

}
