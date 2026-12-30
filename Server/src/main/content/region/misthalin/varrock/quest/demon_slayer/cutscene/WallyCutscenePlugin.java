package content.region.misthalin.varrock.quest.demon_slayer.cutscene;

import content.data.Quests;

import core.game.activity.ActivityPlugin;
import core.game.activity.CutscenePlugin;
import core.game.node.entity.player.Player;
import core.game.world.map.Location;
import core.game.world.map.build.DynamicRegion;
import core.game.world.repository.Repository;
import core.net.packet.PacketRepository;
import core.net.packet.out.Encoders578;
import core.net.packet.out.PacketContext.CameraContext;
import shared.consts.Music;
import shared.consts.NPCs;

import static core.api.ContentAPIKt.playJingle;

/**
 * The type Wally cutscene plugin.
 * @author 'Vexia
 */
public class WallyCutscenePlugin extends CutscenePlugin {

    /**
     * Instantiates a new Wally cutscene plugin.
     */
    public WallyCutscenePlugin() {
        this(null);
    }

    /**
     * Instantiates a new Wally cutscene plugin.
     *
     * @param player the player
     */
    public WallyCutscenePlugin(final Player player) {
        super("Wally cutscene");
        this.player = player;
    }

    @Override
    public ActivityPlugin newInstance(Player p) throws Throwable {
        return new WallyCutscenePlugin(p);
    }

    @Override
    public void open() {
        player.lock();
        PacketRepository.send(Encoders578.CAMERA_VIEW_PACKET, new CameraContext(player, CameraContext.CameraType.POSITION, player.getLocation().getX() + 2, player.getLocation().getY() + 3, 305, 1, 35));
        PacketRepository.send(Encoders578.CAMERA_VIEW_PACKET, new CameraContext(player, CameraContext.CameraType.ROTATION, base.transform(27, 42, 0).getX(), base.transform(27, 42, 0).getY(), 100, 1, 35));
        player.getDialogueInterpreter().open(NPCs.GYPSY_ARIS_882, Repository.findNPC(NPCs.GYPSY_ARIS_882), this);
    }

    @Override
    public void end() {
        super.end();
        player.unlock();
    }

    @Override
    public void fade() {
        playJingle(player, 196);
        player.getQuestRepository().getQuest(Quests.DEMON_SLAYER.getQuestName()).start(player);
        player.getDialogueInterpreter().open(NPCs.GYPSY_ARIS_882, Repository.findNPC(NPCs.GYPSY_ARIS_882), this);
    }

    @Override
    public Location getSpawnLocation() {
        return Location.create(3203, 3423, 0);
    }

    @Override
    public Location getStartLocation() {
        return base.transform(26, 38, 0);
    }

    @Override
    public void configure() {
        region = DynamicRegion.create(12852);
        setRegionBase();
        registerRegion(region.getId());
    }

}
