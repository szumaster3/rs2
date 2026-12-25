package core.game.world.map;

import core.cache.def.impl.SceneryDefinition;
import core.game.system.task.Pulse;
import core.game.node.entity.player.Player;
import core.game.node.item.GroundItem;
import core.game.node.scenery.Constructed;
import core.game.node.scenery.Scenery;
import core.game.world.map.build.DynamicRegion;
import core.game.world.map.build.LandscapeParser;
import core.game.world.update.flag.chunk.ObjectUpdateFlag;
import core.net.packet.out.Encoders578;

import java.util.ArrayList;
import java.util.List;

/**
 * A region chunk, used for easily modifying objects.
 *
 * @author Emperor
 */
public class BuildRegionChunk extends RegionChunk {
    private List<Pulse> detachedTimers;

    public void trackDetachedTimer(Pulse pulse) {
        if (detachedTimers == null) detachedTimers = new ArrayList<>();
        detachedTimers.add(pulse);
    }

    public void untrackDetachedTimer(Pulse pulse) {
        if (detachedTimers == null) return;
        detachedTimers.remove(pulse);
        if (detachedTimers.isEmpty()) detachedTimers = null;
    }


    /**
     * The maximum amount of objects to be stored on one tile in the chunk.
     */
    public static final int ARRAY_SIZE = 10;

    /**
     * The list of changes made.
     */
    private final Scenery[][][] objects;

    /**
     * Clipping for scenery not retained in the source region's object list.
     * These placements are relative to the chunk and are not interaction objects.
     */
    private List<ClippingPlacement> clippingPlacements;
    private boolean copiedClippingInstalled;
    // Only allocated for detached chunks with anchors outside the local grid.
    private List<Scenery> externalObjects;

    /**
     * Finds an owned external anchor using absolute destination coordinates.
     */
    public Scenery findExternal(int x, int y, int objectId) {
        if (externalObjects == null) return null;
        Scenery fallback = null;
        for (Scenery object : externalObjects) {
            Location loc = object.getLocation();
            if (!object.isRenderable() || loc.getX() != x || loc.getY() != y) continue;
            if (objectId == object.getId()) return object;
            if (objectId == -1) {
                if (object.getDefinition().hasOptions(false)) return object;
                if (fallback == null) fallback = object;
            }
        }
        return fallback;
    }

    /**
     * Identity check includes hidden originals, unlike interaction lookup.
     */
    public boolean ownsExternal(Scenery object) {
        if (externalObjects == null) return false;
        for (Scenery candidate : externalObjects) {
            if (candidate == object) return true;
        }
        return false;
    }

    /**
     * Returns this owner's instance matching the placement, preferring identity and then a visible equal.
     */
    public Scenery findEquivalentExternal(Scenery object) {
        if (externalObjects == null) return null;
        if (ownsExternal(object)) return object;
        for (Scenery candidate : externalObjects) {
            if (candidate.isRenderable() && candidate.equals(object)) return candidate;
        }
        return null;
    }

    public boolean hasVisibleExternal(Location location, int layer) {
        if (externalObjects == null) return false;
        for (Scenery object : externalObjects) {
            if (object.isRenderable() && object.getLocation().equals(location)
                    && sceneryLayer(object.getType()) == layer) return true;
        }
        return false;
    }

    /**
     * If this chunk is still the one installed in its slot.
     */
    public boolean isInstalled() {
        Location base = plane.getRegion().getBaseLocation();
        return plane.getRegion().isLoaded()
                && RegionManager.peekRegion(base.getX() >> 6, base.getY() >> 6) == plane.getRegion()
                && plane.getChunks()[currentBase.getLocalX() >> 3][currentBase.getLocalY() >> 3] == this;
    }

    public void applyOwnedClipping(Scenery object) {
        clip(object.getLocation(), object.getId(), object.getType(), object.getRotation(), true);
    }

    public void removeOwnedClippingOf(Scenery object) {
        clip(object.getLocation(), object.getId(), object.getType(), object.getRotation(), false);
    }

    /**
     * Queues live zone updates for external anchors in their destination zones.
     * Newly visible chunks receive the snapshot instead, so nothing is sent twice.
     *
     * @param removing If this chunk is about to be uninstalled.
     */
    public void flagExternalChanges(boolean removing) {
        if (externalObjects == null) return;
        for (Scenery object : externalObjects) {
            if (removing && !object.isRenderable()) continue;
            Location loc = object.getLocation();
            Region region = RegionManager.peekRegion(loc.getX() >> 6, loc.getY() >> 6);
            if (!(region instanceof DynamicRegion) || !region.isLoaded() || !region.isViewed()) continue;
            RegionChunk destination = region.getPlanes()[loc.getZ()].getChunks()
                    [loc.getLocalX() >> 3][loc.getLocalY() >> 3];
            if (destination != null) destination.flag(new ObjectUpdateFlag(object, removing || !object.isRenderable()));
        }
    }

    private static boolean outside(int x, int y) {
        return x < 0 || x >= SIZE || y < 0 || y >= SIZE;
    }


    private static final class ClippingPlacement {
        private final int x, y, id, type, rotation;

        private ClippingPlacement(int x, int y, int id, int type, int rotation) {
            this.x = x;
            this.y = y;
            this.id = id;
            this.type = type;
            this.rotation = rotation;
        }
    }

    void addClippingPlacement(int x, int y, int id, int type, int rotation) {
        if (clippingPlacements == null) {
            clippingPlacements = new ArrayList<>();
        }
        clippingPlacements.add(new ClippingPlacement(x, y, id, type, rotation));
    }

    /**
     * Constructs a new {@code BuildRegionChunk} {@code Object}
     *
     * @param base     The base location.
     * @param rotation The rotation.
     * @param plane    The region plane.
     */
    public BuildRegionChunk(Location base, int rotation, RegionPlane plane) {
        super(base, rotation, plane, false);
        this.objects = new Scenery[ARRAY_SIZE][][];
    }

    public BuildRegionChunk(Location base, int rotation, RegionPlane plane, Scenery[][] objects) {
        this(base, rotation, plane);
        if (objects == null) return;
        for (int x = 0; x < SIZE; x++) {
            for (int y = 0; y < SIZE; y++) {
                Scenery object = objects[x][y];
                if (object != null && object.getId() != 0) {
                    getObjects(0)[x][y] = copyObject(object, object.getRotation(), object.getLocation());
                }
            }
        }
    }

    /**
     * Copies an additional source layer without sharing mutable scenery state.
     */
    void copyPlacement(int x, int y, Scenery object) {
        store(objects, x, y, copyObject(object, object.getRotation(), object.getLocation()));
    }

    /**
     * Appends only external changes anchored in the destination zone.
     */
    void appendExternalUpdate(Location destination, ZoneBatch batch, boolean removals) {
        if (externalObjects == null) return;
        for (Scenery object : externalObjects) {
            Location loc = object.getLocation();
            if (loc.getZ() != destination.getZ()
                    || outside(loc.getX() - destination.getX(), loc.getY() - destination.getY())) continue;
            if (removals && !object.isRenderable()) {
                batch.append(buffer -> Encoders578.writeSceneryRemoval(buffer, object));
            } else if (!removals && object instanceof Constructed && object.isRenderable()) {
                batch.append(buffer -> Encoders578.writeSceneryAddition(buffer, object));
            }
        }
    }

    @Override
    protected void appendUpdate(Player player, ZoneBatch batch) {
        for (Scenery[][] layer : objects) {
            if (layer == null) continue;
            for (Scenery[] column : layer) {
                for (Scenery object : column) {
                    if (object != null && !object.isRenderable()) {
                        batch.append(buffer -> Encoders578.writeSceneryRemoval(buffer, object));
                    }
                }
            }
        }
        for (Scenery[][] layer : objects) {
            if (layer == null) continue;
            for (Scenery[] column : layer) {
                for (Scenery object : column) {
                    if (object instanceof Constructed && object.isRenderable()) {
                        batch.append(buffer -> Encoders578.writeSceneryAddition(buffer, object));
                    }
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

    @Override
    public void rotate(Direction direction) {
        int angle = direction.toInteger();
        if (angle < 0 || angle > 3) {
            throw new IllegalArgumentException("Chunk rotation must be cardinal");
        }
        int turns = (angle - rotation) & 3;
        if (turns == 0) {
            return;
        }
        if (copiedClippingInstalled) {
            throw new IllegalStateException("Cannot rotate a chunk with installed copied clipping");
        }
        // Rotate a detached copy before installing it in the destination region.
        Scenery[][][] rotated = new Scenery[ARRAY_SIZE][][];
        List<Scenery> external = null;
        for (Scenery[][] layer : objects) {
            if (layer == null) continue;
            for (int x = 0; x < SIZE; x++) {
                for (int y = 0; y < SIZE; y++) {
                    Scenery object = layer[x][y];
                    if (object == null) {
                        continue;
                    }
                    int[] pos = getRotatedPosition(x, y, object.getDefinition().sizeX,
                            object.getDefinition().sizeY, object.getRotation(), turns);
                    Scenery copy = copyObject(object, (object.getRotation() + turns) & 3,
                            currentBase.transform(pos[0], pos[1], 0));
                    if (outside(pos[0], pos[1])) {
                        if (external == null) external = new ArrayList<>();
                        external.add(copy);
                    } else {
                        store(rotated, pos[0], pos[1], copy);
                    }
                }
            }
        }
        if (externalObjects != null) {
            for (Scenery object : externalObjects) {
                Location loc = object.getLocation();
                int[] pos = getRotatedPosition(loc.getX() - currentBase.getX(),
                        loc.getY() - currentBase.getY(), object.getDefinition().sizeX,
                        object.getDefinition().sizeY, object.getRotation(), turns);
                Scenery copy = copyObject(object, (object.getRotation() + turns) & 3,
                        currentBase.transform(pos[0], pos[1], 0));
                if (outside(pos[0], pos[1])) {
                    if (external == null) external = new ArrayList<>();
                    external.add(copy);
                } else {
                    store(rotated, pos[0], pos[1], copy);
                }
            }
        }
        if (clippingPlacements != null) {
            List<ClippingPlacement> rotatedClipping = new ArrayList<>(clippingPlacements.size());
            for (ClippingPlacement placement : clippingPlacements) {
                SceneryDefinition def = SceneryDefinition.forId(placement.id);
                int sizeX = def.sizeX;
                int sizeY = def.sizeY;
                int[] pos = getRotatedPosition(placement.x, placement.y, sizeX, sizeY, placement.rotation, turns);
                rotatedClipping.add(new ClippingPlacement(pos[0], pos[1], placement.id, placement.type,
                        (placement.rotation + turns) & 3));
            }
            clippingPlacements = rotatedClipping;
        }
        System.arraycopy(rotated, 0, objects, 0, objects.length);
        externalObjects = external;
        rotation = angle;
    }

    @Override
    public BuildRegionChunk copy(RegionPlane plane) {
        BuildRegionChunk chunk = new BuildRegionChunk(base, rotation, plane);
        // Scenery locations are relative to the current base, which may differ from the template base.
        chunk.currentBase = currentBase;
        for (int i = 0; i < chunk.objects.length; i++) {
            if (objects[i] == null) continue;
            for (int x = 0; x < SIZE; x++) {
                for (int y = 0; y < SIZE; y++) {
                    Scenery o = objects[i][x][y];
                    if (o != null) {
                        chunk.getObjects(i)[x][y] = copyObject(o, o.getRotation(), o.getLocation());
                    }
                }
            }
        }
        if (clippingPlacements != null) {
            chunk.clippingPlacements = new ArrayList<>(clippingPlacements);
        }
        if (externalObjects != null) {
            chunk.externalObjects = new ArrayList<>(externalObjects.size());
            for (Scenery object : externalObjects) {
                chunk.externalObjects.add(copyObject(object, object.getRotation(), object.getLocation()));
            }
        }
        return chunk;
    }

    private static Scenery copyObject(Scenery object, int rotation, Location location) {
        Scenery copy = object.transform(object.getId(), rotation, location);
        if (object instanceof Constructed) {
            copy = copy.asConstructed();
        }
        copy.setActive(object.isActive());
        copy.setRenderable(object.isRenderable());
        return copy;
    }

    @Override
    public void rebuildFlags(RegionPlane from) {
        super.copyTerrain(from);
        for (Scenery[][] layer : objects) {
            if (layer == null) continue;
            for (Scenery[] column : layer) {
                for (Scenery object : column) {
                    if (object != null && object.isRenderable()) {
                        applyOwnedClipping(object);
                    }
                }
            }
        }
        if (externalObjects != null) {
            for (Scenery object : externalObjects) {
                if (object.isRenderable()) applyOwnedClipping(object);
            }
        }
        if (clippingPlacements != null) {
            for (ClippingPlacement placement : clippingPlacements) {
                clip(currentBase.transform(placement.x, placement.y, 0), placement.id, placement.type,
                        placement.rotation, true);
            }
            copiedClippingInstalled = true;
        }
    }

    /**
     * Applies or removes one placement without creating or loading regions. An anchor in a loaded
     * dynamic neighbour is registered there; an anchor outside the instance stays registered on the
     * owner plane with an off-region local coordinate, so the tiles inside the instance still clip.
     */
    private void clip(Location loc, int id, int type, int rotation, boolean add) {
        if (loc.getZ() != plane.getPlane()) {
            throw new IllegalStateException("Unexpected clipping anchor plane");
        }
        Location origin = plane.getRegion().getBaseLocation();
        int x = loc.getX() - origin.getX();
        int y = loc.getY() - origin.getY();
        // Keep the source identity tied to the owner even when the anchor crosses a region.
        if (add) {
            LandscapeParser.applyClippingFlagsFor(plane, x, y, id, type, rotation);
        } else {
            LandscapeParser.removeClippingFlagsFor(plane, x, y, id, type, rotation);
        }
    }

    /**
     * Removes local owned scenery contributions without allocating per-tile arrays.
     */
    public void removeOwnedClipping() {
        removeCopiedClipping();
        if (externalObjects != null) {
            for (Scenery object : externalObjects) {
                if (object.isRenderable()) removeOwnedClippingOf(object);
            }
        }
        for (Scenery[][] layer : objects) {
            if (layer == null) continue;
            for (Scenery[] column : layer) {
                for (Scenery object : column) {
                    if (object != null && object.isRenderable()) {
                        removeOwnedClippingOf(object);
                    }
                }
            }
        }
    }

    /**
     * Removes the clipping contributed by the omitted scenery in this chunk.
     */
    public void removeCopiedClipping() {
        if (copiedClippingInstalled && clippingPlacements != null) {
            for (ClippingPlacement placement : clippingPlacements) {
                clip(currentBase.transform(placement.x, placement.y, 0), placement.id, placement.type,
                        placement.rotation, false);
            }
            copiedClippingInstalled = false;
        }
    }

    /**
     * Stops scenery-owned timers before this chunk loses ownership of its objects.
     * Hidden originals are included; no tile arrays are allocated during teardown.
     */
    public void cancelSceneryTimers() {
        if (detachedTimers != null) {
            for (Pulse pulse : detachedTimers) pulse.stop();
            detachedTimers = null;
        }
        if (externalObjects != null) {
            for (Scenery object : externalObjects) cancelSceneryTimer(object);
        }
        for (Scenery[][] layer : objects) {
            if (layer == null) continue;
            for (Scenery[] column : layer) {
                for (Scenery object : column) cancelSceneryTimer(object);
            }
        }
    }

    private static void cancelSceneryTimer(Scenery object) {
        if (object != null && object.getRestorePulse() != null) {
            object.getRestorePulse().stop();
            object.setRestorePulse(null);
        }
    }

    @Override
    public void clear() {
        cancelSceneryTimers();
        // Local anchors can clip across region boundaries as well as external anchors.
        removeOwnedClipping();
        super.clear();
        clippingPlacements = null;
        externalObjects = null;
        java.util.Arrays.fill(objects, null);
    }

    /**
     * Removes the scenery.
     *
     * @param object The object to remove.
     */
    public void remove(Scenery object) {
        if (ownsExternal(object)) {
            if (object instanceof Constructed) {
                for (int i = 0; i < externalObjects.size(); i++) {
                    if (externalObjects.get(i) == object) {
                        externalObjects.remove(i);
                        break;
                    }
                }
                if (externalObjects.isEmpty()) externalObjects = null;
            } else {
                object.setRenderable(false);
            }
            object.setActive(false);
            return;
        }
        int chunkX = object.getLocation().getChunkOffsetX();
        int chunkY = object.getLocation().getChunkOffsetY();
        for (int i = 0; i < objects.length; i++) {
            if (objects[i] != null && objects[i][chunkX][chunkY] == object) {
                if (object instanceof Constructed) {
                    objects[i][chunkX][chunkY] = null;
                } else {
                    object.setRenderable(false);
                }
                object.setActive(false);
                return;
            }
        }
    }

    /**
     * Stores an object on the region chunk.
     *
     * @param object The object.
     */
    public void store(Scenery object) {
        Location loc = object.getLocation();
        if (outside(loc.getX() - currentBase.getX(), loc.getY() - currentBase.getY())) {
            if (!ownsExternal(object)) {
                if (externalObjects == null) externalObjects = new ArrayList<>();
                externalObjects.add(object);
            }
            object.setActive(true);
            object.setRenderable(true);
            return;
        }
        int chunkX = object.getLocation().getChunkOffsetX();
        int chunkY = object.getLocation().getChunkOffsetY();
        store(objects, chunkX, chunkY, object);
        object.setActive(true);
        object.setRenderable(true);
    }

    private static void store(Scenery[][][] layers, int x, int y, Scenery object) {
        for (Scenery[][] layer : layers) {
            if (layer != null && layer[x][y] == object) {
                return;
            }
        }
        for (int i = 0; i < layers.length; i++) {
            if (layers[i] == null) layers[i] = new Scenery[SIZE][SIZE];
            if (layers[i][x][y] == null) {
                layers[i][x][y] = object;
                return;
            }
        }
        throw new IllegalStateException("Too many scenery objects at " + object.getLocation());
    }

    /**
     * Gets the objects index for the given object id.
     *
     * @param x        The x-coordinate on the region chunk.
     * @param y        The y-coordinate on the region chunk.
     * @param objectId The object id.
     */
    public int getIndex(int x, int y, int objectId) {
        int first = -1;
        for (int i = 0; i < objects.length; i++) {
            Scenery o = get(x, y, i);
            if (o == null || !o.isRenderable()) {
                continue;
            }
            if (objectId == o.getId() || (objectId == -1 && o.getDefinition().hasOptions(false))) {
                return i;
            }
            if (first == -1) {
                first = i;
            }
        }
        return objectId == -1 ? first : -1;
    }

    /**
     * Copy of the external anchors owned by this chunk, safe to modify while iterating.
     */
    public List<Scenery> getExternalObjects() {
        return externalObjects == null ? java.util.Collections.emptyList() : new ArrayList<>(externalObjects);
    }

    /**
     * Coordinates are chunk relative and lie outside 0..7 for external anchors.
     */
    public Scenery find(int x, int y, int objectId) {
        if (outside(x, y)) {
            return findExternal(currentBase.getX() + x, currentBase.getY() + y, objectId);
        }
        int index = getIndex(x, y, objectId);
        return index == -1 ? null : get(x, y, index);
    }

    /**
     * Gets a scenery.
     *
     * @param x     The chunk x-coordinate.
     * @param y     The chunk y-coordinate.
     * @param index The index (0 = default).
     * @return The object.
     */
    public Scenery get(int x, int y, int index) {
        return objects[index] == null ? null : objects[index][x][y];
    }

    @Override
    public Scenery getLayer(int x, int y, int layer) {
        Scenery hidden = null;
        for (Scenery[][] entries : objects) {
            if (entries == null) continue;
            Scenery candidate = entries[x][y];
            if (candidate == null || sceneryLayer(candidate.getType()) != layer) continue;
            if (candidate.isRenderable()) return candidate;
            if (hidden == null) hidden = candidate;
        }
        return hidden;
    }

    @Override
    public Scenery[] getObjects(int chunkX, int chunkY) {
        Scenery[] objects = new Scenery[ARRAY_SIZE];
        for (int i = 0; i < ARRAY_SIZE; i++) {
            objects[i] = get(chunkX, chunkY, i);
        }
        return objects;
    }

    /**
     * Gets the objects.
     *
     * @param index The index.
     * @return The objects array.
     */
    public Scenery[][] getObjects(int index) {
        if (objects[index] == null) objects[index] = new Scenery[SIZE][SIZE];
        return objects[index];
    }

    @Override
    public void setCurrentBase(Location currentBase) {
        for (int i = 0; i < objects.length; i++) {
            if (objects[i] == null) continue;
            for (int x = 0; x < objects[i].length; x++) {
                for (int y = 0; y < objects[i][x].length; y++) {
                    if (objects[i][x][y] != null) {
                        Location newLoc = currentBase.transform(x, y, 0);
                        objects[i][x][y].setLocation(newLoc);
                    }
                }
            }
        }
        if (externalObjects != null) {
            for (Scenery object : externalObjects) {
                Location loc = object.getLocation();
                object.setLocation(currentBase.transform(loc.getX() - this.currentBase.getX(),
                        loc.getY() - this.currentBase.getY(), 0));
            }
        }
        super.setCurrentBase(currentBase);
    }
}
