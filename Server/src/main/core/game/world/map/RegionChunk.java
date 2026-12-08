package core.game.world.map;

import core.game.node.entity.player.Player;
import core.game.node.item.GroundItem;
import core.game.node.item.GroundItemManager;
import core.game.node.item.Item;
import core.game.node.scenery.Scenery;
import core.game.world.map.build.DynamicRegion;
import core.game.world.map.build.LandscapeParser;
import core.game.world.map.build.RegionFlags;
import core.game.world.update.flag.UpdateFlag;
import core.game.world.update.flag.chunk.AnimateObjectUpdateFlag;
import core.game.world.update.flag.chunk.GraphicUpdateFlag;
import core.game.world.update.flag.chunk.ProjectileUpdateFlag;
import core.net.IoSession;
import core.net.packet.ServerProt;
import core.net.packet.IoBuffer;
import core.net.packet.out.Encoders578;
import core.tools.Log;

import java.util.ArrayList;
import java.util.List;
import java.nio.ByteBuffer;
import java.util.function.Consumer;
import shared.consts.Items;

import static core.api.ContentAPIKt.log;

/**
 * Represents a region chunk.
 *
 * @author Emperor
 * @author Emperor, Player Name
 */
public class RegionChunk {

    /**
     * The chunk size.
     */
    public static final int SIZE = 8;

    /**
     * The base location of the copied region chunk.
     */
    protected Location base;

    /**
     * The current base location.
     */
    protected Location currentBase;

    /**
     * The region plane.
     */
    protected RegionPlane plane;

    /**
     * The items in this chunk.
     */
    protected List<GroundItem> items;

    /**
     * The scenerys in this chunk.
     */
    protected Scenery[][] objects;

    /**
     * The rotation.
     */
    protected int rotation;

    /**
     * The update flags.
     */
    private List<UpdateFlag<?>> flags = new ArrayList<>(20);

    /**
     * Constructs a new {@code RegionChunk} {@code Object}.
     *
     * @param base     The base location of the region chunk.
     * @param rotation The rotation.
     */
    public RegionChunk(Location base, int rotation, RegionPlane plane) {
        this.base = base;
        this.currentBase = base;
        this.rotation = rotation;
        this.plane = plane;
        this.objects = new Scenery[SIZE][SIZE];
    }

    /**
     * Copies the region chunk.
     *
     * @param plane The region plane.
     * @return The region chunk.
     */
    public BuildRegionChunk copy(RegionPlane plane) {
        BuildRegionChunk chunk = new BuildRegionChunk(base, rotation, plane, this.objects);
        int regionId = this.plane.getRegion().getId();
        int sourcePlane = this.plane.getPlane();
        int baseX = currentBase.getLocalX();
        int baseY = currentBase.getLocalY();
        for (int x = 0; x < SIZE; x++) {
            for (int y = 0; y < SIZE; y++) {
                Scenery object = objects[x][y];
                for (RegionFlags.ClipSource source : RegionManager.getSceneryClippingSources(regionId, sourcePlane, baseX + x, baseY + y)) {
                    if (object != null && object.isRenderable() && object.getId() != 0
                            && object.getId() == source.getObjectId() && object.getType() == source.getType()
                            && object.getRotation() == source.getRotation()) {
                        continue;
                    }
                    chunk.addClippingPlacement(x, y, source.getObjectId(), source.getType(), source.getRotation());
                }
            }
        }
        return chunk;
    }

    /**
     * Registers an update flag.
     *
     * @param flag The flag.
     */
    public void flag(UpdateFlag<?> flag) {
        flags.add(flag);
    }

    /**
     * Clears the region chunk.
     */
    public void clear() {
        flags.clear();
        if (items != null && plane.getRegion() instanceof DynamicRegion) {
            // Region.unload clears the chunks before DynamicRegion.flagInactive
            // can inspect their items. Unregister them while they are still accessible.
            GroundItemManager.getItems().removeAll(items);
            items.clear();
            items = null;
        }
    }

    /**
     * Updates the region chunk.
     *
     * @param player The player.
     */
    public void synchronize(Player player) {
        if (!isInScene(player)) return;
        ZoneBatch batch = new ZoneBatch(player, currentBase);
        appendUpdate(player, batch);
        // Persistent scenery/items are already represented by the snapshot.
        // Only transient updates still need to be replayed on a newly visible chunk.
        for (UpdateFlag<?> flag : flags.toArray(new UpdateFlag<?>[0])) {
            if (flag instanceof ProjectileUpdateFlag || flag instanceof GraphicUpdateFlag
                    || flag instanceof AnimateObjectUpdateFlag) {
                batch.append(buffer -> flag.writeDynamic(buffer, player));
            }
        }
        batch.flush();
    }

    /**
     * Writes the region chunk update data on the buffer.
     *
     * @param player The player we're updating for.
     * @param batch The bounded zone packet writer.
     */
    protected void appendUpdate(Player player, ZoneBatch batch) {
        int baseX = currentBase.getLocalX();
        int baseY = currentBase.getLocalY();
        for (int x = 0; x < SIZE; x++) {
            for (int y = 0; y < SIZE; y++) {
                Scenery dyn = objects[x][y];
                if (dyn == null || plane.getObjects() == null) {
                    continue;
                }
                Scenery stat = plane.getObjects()[baseX + x][baseY + y];
                if (!dyn.isRenderable() && stat != null) {
                    batch.append(buffer -> Encoders578.writeSceneryRemoval(buffer, stat));
                } else if (dyn != stat) {
                    if (stat != null) {
                        batch.append(buffer -> Encoders578.writeSceneryRemoval(buffer, stat));
                    }
                    batch.append(buffer -> Encoders578.writeSceneryAddition(buffer, dyn));
                }
            }
        }
        ArrayList<GroundItem> totalItems = drawItems(items, player);
        for (GroundItem item : totalItems) {
            if (item != null && item.isActive() && !item.isRemoved() && item.getLocation() != null) {
                if (!item.isPrivate() || item.droppedBy(player)) {
                    batch.append(buffer -> Encoders578.writeGroundItemAddition(buffer, item));
                }
            }
        }
    }


    public ArrayList<GroundItem> drawItems(List<GroundItem> items, Player player) {
        ArrayList<GroundItem> totalItems = items != null ? new ArrayList<GroundItem>(items) : new ArrayList<GroundItem>();

        if (player.getAttribute("chunkdraw", false)) {
            Location l = currentBase;
            for (int x = 0; x < SIZE; x++) {
                for (int y = 0; y < SIZE; y++) {
                    boolean add = false;
                    if (y == 0 || y == SIZE - 1)
                        add = true;
                    else if (x == 0 || x == SIZE - 1)
                        add = true;
                    if (add)
                        totalItems.add(new GroundItem(new Item(Items.ABYSSAL_WHIP_13444), l.transform(x, y, 0), player));
                }
            }
        }

        if (player.getAttribute("regiondraw", false)) {
            Location l = currentBase;
            int localX = l.getLocalX();
            int localY = l.getLocalY();

            for (int x = 0; x < SIZE; x++)
                for (int y = 0; y < SIZE; y++) {
                    boolean add = false;
                    if (localY == 0 || localY == 56)
                        if (localY == 0 && y == 0)
                            add = true;
                        else if (localY == 56 && y == SIZE - 1)
                            add = true;
                    if (localX == 0 || localX == 56)
                        if (localX == 0 && x == 0)
                            add = true;
                        else if (localX == 56 && x == SIZE - 1)
                            add = true;

                    if (add)
                        totalItems.add(new GroundItem(new Item(Items.ABYSSAL_WHIP_13444), l.transform(x, y, 0), player));
                }
        }

        if (player.getAttribute("clippingdraw", false)) {
            Location l = currentBase;
            for (int x = 0; x < SIZE; x++) {
                for (int y = 0; y < SIZE; y++) {
                    int flag = RegionManager.getClippingFlag(l.getZ(), l.getX() + x, l.getY() + y);
                    if (flag > 0) {
                        totalItems.add(new GroundItem(new Item(flag), l.transform(x, y, 0), player));
                    }
                }
            }
        }

        return totalItems;
    }

    /**
     * Sends all the update flags.
     */
    public void update(Player player) {
        if (isUpdated() && isInScene(player)) {
            ZoneBatch batch = new ZoneBatch(player, currentBase);
            for (UpdateFlag<?> flag : flags.toArray(new UpdateFlag<?>[0])) {
                batch.append(buffer -> flag.writeDynamic(buffer, player));
            }
            batch.flush();
        }
    }

    private boolean isInScene(Player player) {
        Location scene = player.getPlayerFlags().getLastSceneGraph();
        if (scene == null || player.getSession() == null || !player.getSession().isActive()) return false;
        int x = currentBase.getSceneX(scene), y = currentBase.getSceneY(scene);
        return currentBase.getZ() == player.getLocation().getZ() && x >= 0 && x <= 96 && y >= 0 && y <= 96;
    }

    /** Writes complete enclosed records, repeating the three-byte zone header per frame. */
    protected static final class ZoneBatch {
        private final Player player;
        private final IoSession session;
        private final Location base;
        private final IoBuffer scratch = new IoBuffer();
        private IoBuffer packet;

        private ZoneBatch(Player player, Location base) {
            this.player = player;
            this.session = player.getSession();
            this.base = base;

        }

        void append(Consumer<IoBuffer> writer) {
            scratch.clear();
            writer.accept(scratch);
            ByteBuffer record = scratch.toByteBuffer().duplicate();
            record.flip();
            if (!record.hasRemaining()) return;
            if (record.remaining() > ServerProt.MAX_PAYLOAD_SIZE - 3) {
                throw new IllegalArgumentException("Zone record exceeds client payload capacity");
            }
            if (packet != null && packet.toByteBuffer().position() + record.remaining() > ServerProt.MAX_PAYLOAD_SIZE) {
                flush();
            }
            if (packet == null) {
                packet = Encoders578.chunkUpdateBuffer(player, base);
            }
            packet.put(record);
        }

        void flush() {
            if (packet != null && packet.toByteBuffer().position() > 3 && session != null && session.isActive()
                    && player.getSession() == session) {
                session.write(packet);
            }
            packet = null;
        }
    }

    /**
     * Rotates the chunk.
     *
     * @param direction The direction.
     */
    public void rotate(Direction direction) {
        if (rotation != 0) {
            log(this.getClass(), Log.ERR, "Region chunk was already rotated!");
            return;
        }
        Scenery[][] copy = new Scenery[SIZE][SIZE];
        Scenery[][] staticCopy = new Scenery[SIZE][SIZE];
        int baseX = currentBase.getLocalX();
        int baseY = currentBase.getLocalY();
        for (int x = 0; x < SIZE; x++) {
            for (int y = 0; y < SIZE; y++) {
                copy[x][y] = objects[x][y];
                staticCopy[x][y] = plane.getObjects()[baseX + x][baseY + y];
                objects[x][y] = plane.getObjects()[baseX + x][baseY + y] = null;
                plane.getFlags().clearFlag(baseX + x, baseY + y);
            }
        }
        rotation = direction.toInteger();
        for (int x = 0; x < SIZE; x++) {
            for (int y = 0; y < SIZE; y++) {
                Scenery object = copy[x][y];
                Scenery stat = staticCopy[x][y];
                boolean match = object == stat;
                if (stat == null) {
                    continue;
                }
                int[] pos = getRotatedPosition(x, y, stat.getDefinition().sizeX, stat.getDefinition().sizeY, stat.getRotation(), rotation);
                if (object != null) {
                    object = object.transform(object.getId(), (object.getRotation() + rotation) % 4, object.getLocation().transform(pos[0] - x, pos[1] - y, 0));
                    LandscapeParser.flagScenery(plane, baseX + pos[0], baseY + pos[1], object, true, true);
                }
                if (match) {
                    stat = object;
                } else {
                    stat = stat.transform(stat.getId(), (stat.getRotation() + rotation) % 4, stat.getLocation().transform(pos[0] - x, pos[1] - y, 0));
                }
                plane.getObjects()[baseX + pos[0]][baseY + pos[1]] = stat;
            }
        }
    }

    /**
     * Gets the new coordinates for an object/chunk tile when rotating.
     *
     * @param x             The current x-coordinate.
     * @param y             The current y-coordinate.
     * @param sizeX         The x-size of the object.
     * @param sizeY         The y-size of the object.
     * @param rotation      The object rotation.
     * @param chunkRotation The chunk rotation.
     * @return The new x-coordinate.
     */
    public static int[] getRotatedPosition(int x, int y, int sizeX, int sizeY, int rotation, int chunkRotation) {
        chunkRotation &= 3;
        if ((rotation & 0x1) == 1) {
            int s = sizeX;
            sizeX = sizeY;
            sizeY = s;
        }
        if (chunkRotation == 0) {
            return new int[]{x, y};
        }
        if (chunkRotation == 1) {
            return new int[]{y, 7 - x - (sizeX - 1)};
        }
        if (chunkRotation == 2) {
            return new int[]{7 - x - (sizeX - 1), 7 - y - (sizeY - 1)};
        }
        return new int[]{7 - y - (sizeY - 1), x};
    }

    /**
     * Gets the items.
     *
     * @return The items.
     */
    public List<GroundItem> getItems() {
        if (items == null) {
            items = new ArrayList<GroundItem>();
        }
        return items;
    }

    /**
     * Sets the items.
     *
     * @param items The items to set.
     */
    public void setItems(List<GroundItem> items) {
        this.items = items;
    }

    /**
     * Gets the scenerys located on the coordinates in this chunk.
     *
     * @param chunkX The chunk x-coordinate (0-7).
     * @param chunkY The chunk y-coordinate (0-7).
     * @return The objects.
     */
    public Scenery[] getObjects(int chunkX, int chunkY) {
        return new Scenery[]{objects[chunkX][chunkY]};
    }

    /**
     * Gets the objects.
     *
     * @return The objects.
     */
    public Scenery[][] getObjects() {
        return objects;
    }

    /**
     * Sets the objects.
     *
     * @param objects The objects to set.
     */
    public void setObjects(Scenery[][] objects) {
        this.objects = objects;
    }

    /**
     * Gets the base.
     *
     * @return The base.
     */
    public Location getBase() {
        return base;
    }

    /**
     * Sets the base location of the region to copy.
     *
     * @param base The base location.
     */
    public void setBase(Location base) {
        this.base = base;
    }

    /**
     * Gets the rotation.
     *
     * @return The rotation.
     */
    public int getRotation() {
        return rotation;
    }

    /**
     * Sets the rotation of the region chunk.
     *
     * @param rotation The rotation
     */
    public void setRotation(int rotation) {
        this.rotation = rotation;
    }

    /**
     * Gets the updated.
     *
     * @return The updated.
     */
    public boolean isUpdated() {
        return !flags.isEmpty();
    }

    /**
     * Resets the flags.
     */
    public void resetFlags() {
        flags.clear();
    }

    /**
     * Gets the region plane.
     *
     * @return The plane.
     */
    public RegionPlane getPlane() {
        return plane;
    }

    /**
     * Gets the currentBase.
     *
     * @return The currentBase.
     */
    public Location getCurrentBase() {
        return currentBase;
    }

    /**
     * Sets the currentBase.
     *
     * @param currentBase The currentBase to set.
     */
    public void setCurrentBase(Location currentBase) {
        this.currentBase = currentBase;
    }

    public void rebuildFlags(RegionPlane from) {
        copyTerrain(from);
        for (int x = 0; x < 8; x++) {
            for (int y = 0; y < 8; y++) {
                Location loc = currentBase.transform(x, y, 0);
                Scenery obj = objects[x][y];
                if (obj != null)
                    LandscapeParser.applyClippingFlagsFor(plane, loc.getLocalX(), loc.getLocalY(), obj);
            }
        }
    }

    protected void copyTerrain(RegionPlane from) {
        boolean[][] source = from.getFlags().getLandscape();
        boolean[][] destination = plane.getFlags().getLandscape();
        for (int x = 0; x < SIZE; x++) {
            for (int y = 0; y < SIZE; y++) {
                int[] rotated = getRotatedPosition(x, y, 1, 1, 0, rotation);
                int destX = currentBase.getLocalX() + rotated[0];
                int destY = currentBase.getLocalY() + rotated[1];
                int sourceX = base.getLocalX() + x;
                int sourceY = base.getLocalY() + y;
                destination[destX][destY] = source != null && source[sourceX][sourceY];
                int sourceFlag = from.getFlags().getFlag(sourceX, sourceY);
                if (sourceFlag < 0) {
                    plane.getFlags().invalidateFlag(destX, destY);
                    plane.getProjectileFlags().invalidateFlag(destX, destY);
                    continue;
                }
                plane.getFlags().restoreCopiedTile(destX, destY);
                plane.getProjectileFlags().restoreCopiedTile(destX, destY);
                plane.getFlags().unflag(destX, destY, RegionFlags.SOLID_TILE);
                if ((sourceFlag & RegionFlags.SOLID_TILE) != 0) {
                    plane.getFlags().flagSolidTile(destX, destY);
                }
            }
        }
    }

}
