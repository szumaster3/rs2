package content.region.troll_country.god_wars_dungeon.npc;

import content.region.troll_country.god_wars_dungeon.GodWarsFaction;
import core.api.ContentAPIKt;
import core.game.node.entity.Entity;
import core.game.node.entity.combat.BattleState;
import core.game.node.entity.combat.CombatStyle;
import core.game.node.entity.combat.DeathTask;
import core.game.node.entity.npc.AbstractNPC;
import core.game.node.entity.npc.NPC;
import core.game.node.entity.npc.agg.AggressiveBehavior;
import core.game.node.entity.npc.agg.AggressiveHandler;
import core.game.node.entity.player.Player;
import core.game.node.entity.player.link.TeleportManager;
import core.game.world.map.Location;
import core.game.world.map.RegionManager;
import core.plugin.Initializable;
import core.tools.RandomFunction;
import shared.consts.NPCs;

import java.util.ArrayList;
import java.util.List;

import static core.api.ContentAPIKt.getPathableRandomLocalCoordinate;
import static core.api.ContentAPIKt.sendGraphics;

/**
 * @author Emperor
 */
@Initializable
public final class GodWarsNPC extends AbstractNPC {
    private static final int IMP_TELEPORT_CHANCE_ON_HIT = 10;
    private static final int IMP_TELEPORT_CHANCE_ON_TICK = 75;

    private static final AggressiveBehavior AGGRO_BEHAVIOR = new AggressiveBehavior() {

        @Override
        public boolean canSelectTarget(Entity entity, Entity target) {
            if (!target.isActive() || DeathTask.isDead(target) || DeathTask.isDead(entity)) {
                return false;
            }
            if (!target.getProperties().isMultiZone() && target.inCombat()) {
                return false;
            }
            if (target instanceof GodWarsNPC) {
                return ((GodWarsNPC) target).faction != ((GodWarsNPC) entity).faction;
            } else if (target instanceof Player) {
                return !((GodWarsNPC) entity).faction.isProtected((Player) target);
            }
            return false;
        }

        @Override
        public List<Entity> getPossibleTargets(Entity entity, int radius) {
            List<Entity> targets = new ArrayList<>(20);
            for (Player player : RegionManager.getLocalPlayers(entity, radius)) {
                if (canSelectTarget(entity, player)) {
                    targets.add(player);
                }
            }
            if (!targets.isEmpty()) {
                return targets;
            }
            for (NPC npc : RegionManager.getLocalNpcs(entity, radius)) {
                if (canSelectTarget(entity, npc)) {
                    targets.add(npc);
                }
            }
            return targets;
        }
    };

    private GodWarsFaction faction;

    public GodWarsNPC() {
        super(-1, null);
    }

    public GodWarsNPC(int id, Location location) {
        super(id, location);
    }

    @Override
    public void init() {
        super.init();
        setWalks(true);
        faction = GodWarsFaction.forId(getId());
    }

    @Override
    public void setDefaultBehavior() {
        setAggressive(true);
        aggressiveHandler = new AggressiveHandler(this, AGGRO_BEHAVIOR);
    }

    @Override
    public boolean isAttackable(Entity entity, CombatStyle style, boolean message) {
        if (style == CombatStyle.MELEE && faction == GodWarsFaction.ARMADYL && entity instanceof Player) {
            if (message) {
                ((Player) entity).getPacketDispatch().sendMessage("The aviansie is flying too high for you to attack using melee.");
            }
            return false;
        }
        return super.isAttackable(entity, style, message);
    }

    @Override
    public AbstractNPC construct(int id, Location location, Object... objects) {
        return new GodWarsNPC(id, location);
    }

    @Override
    public int[] getIds() {
        return new int[]{
                NPCs.GODWARS_ANCIENT_HELLHOUND_6210,
                NPCs.GODWARS_ANCIENT_IMP_6211,
                NPCs.GODWARS_ANCIENT_WEREWOLF1_6212,
                NPCs.GODWARS_ANCIENT_WEREWOLF2_6213,
                NPCs.GODWARS_ANCIENT_VAMPIRE_6214,
                NPCs.GODWARS_BLOODVELD_6215,
                NPCs.GODWARS_PYREFIEND_1_6216,
                NPCs.ICEFIEND_6217,
                NPCs.GODWARS_GORAK_6218,
                NPCs.GODWARS_SPIRITUAL_ZAMORAK_WARRIOR_6219,
                NPCs.GODWARS_SPIRITUAL_ZAMORAK_RANGER_6220,
                NPCs.GODWARS_SPIRITUAL_ZAMORAK_MAGE_6221,
                NPCs.GODWARS_SPIRITUAL_ARMADYL_WARRIOR_6229,
                NPCs.GODWARS_SPIRITUAL_ARMADYL_RANGER_6230,
                NPCs.GODWARS_SPIRITUAL_ARMADYL_MAGE_6231,
                NPCs.AVIANSIE_6232,
                NPCs.AVIANSIE_6233,
                NPCs.AVIANSIE_6234,
                NPCs.AVIANSIE_6235,
                NPCs.AVIANSIE_6236,
                NPCs.AVIANSIE_6237,
                NPCs.AVIANSIE_6238,
                NPCs.AVIANSIE_6239,
                NPCs.AVIANSIE_6240,
                NPCs.AVIANSIE_6241,
                NPCs.AVIANSIE_6242,
                NPCs.AVIANSIE_6243,
                NPCs.AVIANSIE_6244,
                NPCs.AVIANSIE_6245,
                NPCs.AVIANSIE_6246,
                NPCs.GODWARS_ANCIENT_SARADOMIN_WIZARD_6254,
                NPCs.GODWARS_SPIRITUAL_SARADOMIN_WARRIOR_6255,
                NPCs.GODWARS_SPIRITUAL_SARADOMIN_RANGER_6256,
                NPCs.GODWARS_SPIRITUAL_SARADOMIN_MAGE_6257,
                NPCs.GODWARS_SARADOMIN_KNIGHT_1_6258,
                NPCs.GODWARS_SARADOMIN_KNIGHT_2_6259,
                NPCs.GODWARS_ANCIENT_JOGRE_6268,
                NPCs.GODWARS_ANCIENT_CYCLOPS_6269,
                NPCs.GODWARS_ANCIENT_CYCLOPS2_6270,
                NPCs.GODWARS_ANCIENT_ORK1_6271,
                NPCs.GODWARS_ANCIENT_ORK2_6272,
                NPCs.GODWARS_ANCIENT_ORK3_6273,
                NPCs.GODWARS_ANCIENT_ORK4_6274,
                NPCs.GODWARS_ANCIENT_HOBGOBLIN_6275,
                NPCs.GODWARS_SPIRITUAL_BANDOS_RANGER_6276,
                NPCs.GODWARS_SPIRITUAL_BANDOS_WARRIOR_6277,
                NPCs.GODWARS_SPIRITUAL_BANDOS_MAGE_6278,
                NPCs.GODWARS_GOBLIN1_6279,
                NPCs.GODWARS_GOBLIN2_6280,
                NPCs.GODWARS_GOBLIN3_6281,
                NPCs.GODWARS_GOBLIN4_6282,
                NPCs.GODWARS_GOBLIN5_6283
        };
    }

    @Override
    public void checkImpact(BattleState state) {
        super.checkImpact(state);

        if (getId() == NPCs.GODWARS_ANCIENT_IMP_6211) {
            if (RandomFunction.roll(IMP_TELEPORT_CHANCE_ON_HIT)) {
                getRandomLocAndTeleport();
            }
        }
    }

    @Override
    public void tick() {
        super.tick();

        if (getId() == NPCs.GODWARS_ANCIENT_IMP_6211) {
            if (RandomFunction.roll(IMP_TELEPORT_CHANCE_ON_TICK)) {
                getRandomLocAndTeleport();
            }
        }
    }

    private void getRandomLocAndTeleport() {
        Location teleportLocation = getPathableRandomLocalCoordinate(this, walkRadius, getProperties().getSpawnLocation(), 3);

        if (getLocation() != teleportLocation) {
            sendGraphics(1119, getLocation());
            ContentAPIKt.teleport(this, teleportLocation, TeleportManager.TeleportType.INSTANT);
        }
    }
}
