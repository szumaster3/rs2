package content.region.troll_country.god_wars_dungeon.npc;

import core.game.node.entity.Entity;
import core.game.node.entity.combat.CombatStyle;
import core.game.node.entity.combat.DeathTask;
import core.game.node.entity.npc.AbstractNPC;
import core.game.node.entity.npc.NPC;
import core.game.node.entity.player.Player;
import core.game.world.GameWorld;
import core.game.world.map.Location;
import core.plugin.Initializable;
import shared.consts.NPCs;

/**
 * @author Emperor
 */
@Initializable
public final class GodWarsMinionNPC extends AbstractNPC {

    private NPC boss;

    public GodWarsMinionNPC() {
        super(6223, null);
    }

    public GodWarsMinionNPC(int id, Location location) {
        super(id, location);
    }

    @Override
    public void init() {
        super.init();
        getAggressiveHandler().setAllowTolerance(false);
    }

    @Override
    public void tick() {
        super.tick();
        if (boss != null && boss.inCombat()) {
            Entity target = boss.getAttribute("combat-attacker");
            if (target != null && (target != getProperties().getCombatPulse().getVictim() || !getProperties().getCombatPulse().isAttacking())) {
                if (!getProperties().getCombatPulse().isAttacking() && !DeathTask.isDead(this)) {

                } else {
                    getProperties().getCombatPulse().setVictim(target);
                    face(target);
                }
            }
        }
    }

    @Override
    public void finalizeDeath(Entity killer) {
        super.finalizeDeath(killer);
        getProperties().getCombatPulse().stop();
        if (boss != null && boss.getRespawnTick() > GameWorld.getTicks()) {
            setRespawnTick(boss.getRespawnTick());
        }
    }

    @Override
    public AbstractNPC construct(int id, Location location, Object... objects) {
        return new GodWarsMinionNPC(id, location);
    }

    @Override
    public Object fireEvent(String identifier, Object... args) {
        switch (identifier) {
            case "set_boss":
                boss = (NPC) args[0];
                return true;
        }
        return null;
    }

    @Override
    public boolean isAttackable(Entity entity, CombatStyle style, boolean message) {
        if (boss != null && boss.getId() == 6222 && style == CombatStyle.MELEE && entity instanceof Player) {
            if (message) {
                ((Player) entity).getPacketDispatch().sendMessage("The aviansie is flying too high for you to attack using melee.");
            }
            return false;
        }
        return super.isAttackable(entity, style, message);
    }

    @Override
    public int[] getIds() {
        return new int[]{
                NPCs.TSTANON_KARLAK_6204,
                NPCs.ZAKLN_GRITCH_6206,
                NPCs.BALFRUG_KREEYATH_6208,
                NPCs.WINGMAN_SKREE_6223,
                NPCs.FLOCKLEADER_GEERIN_6225,
                NPCs.FLIGHT_KILISA_6227,
                NPCs.STARLIGHT_6248,
                NPCs.GROWLER_6250,
                NPCs.BREE_6252,
                NPCs.GODWARS_SERGEANT_GOBLIN1_6261,
                NPCs.GODWARS_SERGEANT_GOBLIN2_6263,
                NPCs.GODWARS_SERGEANT_GOBLIN3_6265
        };
    }

}
