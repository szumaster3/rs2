package content.region.misthalin.varrock.quest.romeo_and_juliet.cutscene;

import content.region.misthalin.varrock.quest.romeo_and_juliet.dialogue.JulietDialogue;
import core.game.activity.ActivityPlugin;
import core.game.activity.CutscenePlugin;
import core.game.node.entity.npc.NPC;
import core.game.node.entity.player.Player;
import core.game.node.scenery.Scenery;
import core.game.node.scenery.SceneryBuilder;
import core.game.world.map.Location;
import core.game.world.map.RegionManager;
import core.game.world.map.build.DynamicRegion;
import core.net.packet.PacketRepository;
import core.net.packet.out.Encoders578;
import core.net.packet.out.PacketContext.CameraContext;
import core.plugin.ClassScanner;
import core.plugin.Initializable;
import shared.consts.NPCs;

/**
 * Handles Juliet cutscene.
 * @author 'Vexia (original JulietCutscenePlugin)
 */
@Initializable
public final class JulietCutscene extends CutscenePlugin {

    private static final Location SPAWN_LOCATION = Location.create(3166, 3431, 1);

    /**
     * Instantiates a new Juliet cutscene.
     */
    public JulietCutscene() {
        this(null);
    }

    /**
     * Instantiates a new Juliet cutscene.
     *
     * @param player the player
     */
    public JulietCutscene(final Player player) {
        super("Juliet Cutscene");
        this.player = player;
        ClassScanner.definePlugins(new JulietDialogue());
    }

    @Override
    public boolean start(final Player player, final boolean login, Object... args) {
        NPC juliet = NPC.create(NPCs.JULIET_637, base.transform(29, 39, 1));
        juliet.setWalks(false);
        npcs.add(juliet);
        npcs.add(NPC.create(NPCs.PHILLIPA_3325, base.transform(29, 38, 1)));
        npcs.add(NPC.create(NPCs.DRAUL_LEPTOC_3324, base.transform(26, 41, 1)));
        final Scenery door = RegionManager.getObject(getBase().transform(29, 41, 1));
        SceneryBuilder.remove(door);
        for (NPC npc : npcs) {
            npc.init();
        }
        return super.start(player, login, args);
    }

    @Override
    public void open() {
        int x = player.getLocation().getX();
        int y = player.getLocation().getY();
        CameraContext rot = null;
        CameraContext pos = null;
        int height = 390;
        int speed = 100;
        int other = 1;
        pos = new CameraContext(player, CameraContext.CameraType.POSITION, x, y - 4, height, other, speed);
        rot = new CameraContext(player, CameraContext.CameraType.ROTATION, x, y - 4, height, other, speed);
        PacketRepository.send(Encoders578.CAMERA_VIEW_PACKET, pos);
        PacketRepository.send(Encoders578.CAMERA_VIEW_PACKET, rot);
        for (NPC npc : npcs) {
            npc.face(player);
        }
        npcs.get(1).face(npcs.get(0));
        player.face(npcs.get(0));
        player.getDialogueInterpreter().open(npcs.get(0).getId(), npcs.get(0), this);
        player.lock();
        player.getLocks().lockMovement(1000000);
    }

    @Override
    public void configure() {
        region = DynamicRegion.create(12597);
        setRegionBase();
        registerRegion(region.getId());
    }

    @Override
    public Location getStartLocation() {
        return getBase().transform(30, 39, 1);
    }

    @Override
    public ActivityPlugin newInstance(Player p) throws Throwable {
        return new JulietCutscene(p);
    }

    @Override
    public Location getSpawnLocation() {
        return SPAWN_LOCATION;
    }

    /**
     * Gets phillipia.
     *
     * @return the phillipia
     */
    public NPC getPhillipia() {
        return npcs.get(1);
    }

}
