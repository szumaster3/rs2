package content.global.skill.summoning.familiar.npc;

import content.global.skill.summoning.familiar.Familiar;
import content.global.skill.summoning.familiar.FamiliarSpecial;
import core.cache.def.impl.NPCDefinition;
import core.game.interaction.OptionHandler;
import core.game.node.Node;
import core.game.node.entity.Entity;
import core.game.node.entity.combat.ImpactHandler.HitsplatType;
import core.game.node.entity.combat.equipment.WeaponInterface;
import core.game.node.entity.player.Player;
import core.game.world.map.RegionManager;
import core.game.world.update.flag.context.Animation;
import core.game.world.update.flag.context.Graphics;
import core.plugin.Initializable;
import core.plugin.Plugin;
import core.tools.RandomFunction;
import shared.consts.Items;
import shared.consts.NPCs;

import java.util.List;
import shared.consts.Animations;

/**
 * @author Aero
 * @author Vexia
 */
@Initializable
public class SmokeDevilNPC extends Familiar {

    public SmokeDevilNPC() {
        this(null, NPCs.LORE_DUST_DEVIL_6865);
    }

    public SmokeDevilNPC(Player owner, int id) {
        super(owner, id, 4800, Items.SMOKE_DEVIL_POUCH_12085, 6, WeaponInterface.STYLE_CAST);
    }

    @Override
    public Familiar construct(Player owner, int id) {
        return new SmokeDevilNPC(owner, id);
    }

    @Override
    public void configureFamiliar() {
        NPCDefinition.setOptionHandler("flames", new OptionHandler() {
            @Override
            public Plugin<Object> newInstance(Object arg) throws Throwable {
                return this;
            }

            @Override
            public boolean handle(Player player, Node node, String option) {
                final Familiar familiar = (Familiar) node;
                if (!player.getFamiliarManager().isOwner(familiar)) {
                    return true;
                }

                return true;
            }
        });
    }

    @Override
    protected boolean specialMove(FamiliarSpecial special) {
        if (!isOwnerAttackable()) {
            return false;
        }
        final List<Entity> entitys = RegionManager.getLocalEntitys(this, 1);
        entitys.remove(this);
        entitys.remove(owner);
        visualize(Animation.create(Animations.LORE_DUST_DEVIL_READY_TIMER_7820), Graphics.create(shared.consts.Graphics.LORE_GEYSER_TITAN_BOIL_IMPACT_1375));
        for (Entity e : entitys) {
            if (super.canCombatSpecial(e, false)) {
                e.getImpactHandler().manualHit(this, RandomFunction.random(6), HitsplatType.NORMAL);
            }
        }
        return true;
    }

    @Override
    public int[] getIds() {
        return new int[]{NPCs.LORE_DUST_DEVIL_6865, NPCs.LORE_DUST_DEVIL_COMBAT_6866};
    }

}
