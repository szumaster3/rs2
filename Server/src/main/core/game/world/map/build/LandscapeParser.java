package core.game.world.map.build;

import core.cache.def.impl.SceneryDefinition;
import core.cache.misc.buffer.ByteBufferUtils;
import core.game.node.scenery.Scenery;
import core.game.world.map.BuildRegionChunk;
import core.game.world.map.Location;
import core.game.world.map.Region;
import core.game.world.map.RegionChunk;
import core.game.world.map.RegionManager;
import core.game.world.map.RegionPlane;

import java.nio.ByteBuffer;

/**
 * A utility class used for parsing landscapes.
 *
 * @author Emperor
 */
public final class LandscapeParser {

    /**
     * Parses the landscape.
     *
     * @param r            The region.
     * @param mapscape     The mapscape data.
     * @param storeObjects If all objects should be stored (rather than just the objects with options).
     */
    public static void parse(Region r, byte[][][] mapscape, ByteBuffer buffer, boolean storeObjects) {
        int objectId = -1;
        for (; ; ) {
            int offset = ByteBufferUtils.getBigSmart(buffer);
            if (offset == 0) {
                break;
            }
            objectId += offset;
            int location = 0;
            for (; ; ) {
                offset = ByteBufferUtils.getSmart(buffer);
                if (offset == 0) {
                    break;
                }
                location += offset - 1;
                int y = location & 0x3f;
                int x = location >> 6 & 0x3f;
                int configuration = buffer.get() & 0xFF;
                int rotation = configuration & 0x3;
                int type = configuration >> 2;
                int z = location >> 12;
                r.setObjectCount(r.getObjectCount() + 1);
                int clippingPlane = z - ((mapscape[1][x][y] & 2) != 0 ? 1 : 0);
                int objectPlane = storeObjects ? z : clippingPlane;
                if (z <= 3 && objectPlane >= 0) {
                    Scenery object = new Scenery(objectId, r.getBaseLocation().transform(x, y, objectPlane), type, rotation);
                    if (storeObjects) {
                        // Instance templates select the source plane from the landscape file.
                        r.getPlanes()[z].add(object, x, y, false);
                        if (clippingPlane >= 0) {
                            applyClippingFlagsFor(r.getPlanes()[clippingPlane], x, y, object);
                        }
                    } else {
                        flagScenery(r.getPlanes()[objectPlane], x, y, object, true, false);
                    }
                }
            }
        }
    }

    /**
     * Adds a scenery temporarily.
     *
     * @param object The object to add.
     */
    public static void addScenery(Scenery object) {
        addScenery(object, false);
    }

    /**
     * Adds a replacement, retaining the dynamic owner of an external anchor.
     *
     * @param object The object to add.
     * @param owner  The owner of the replaced external anchor, or null.
     */
    public static void addScenery(Scenery object, BuildRegionChunk owner) {
        if (owner == null) {
            addScenery(object);
            return;
        }
        if (owner.ownsExternal(object) && object.isActive() && object.isRenderable()) return;
        owner.store(object);
        owner.applyOwnedClipping(object);
    }

    /**
     * Adds a scenery.
     *
     * @param object    The object to add.
     * @param landscape If the object should be added permanent.
     */
    public static void addScenery(Scenery object, boolean landscape) {
        Location l = object.getLocation();
        RegionPlane plane = RegionManager.getRegionPlane(l);
        if (!landscape) {
            BuildRegionChunk externalOwner = plane.findExternalOwner(object);
            if (externalOwner != null) {
                addScenery(object, externalOwner);
                return;
            }
        }
        Region.load(plane.getRegion());
        if (!landscape) {
            RegionChunk chunk = plane.getRegionChunk(l.getLocalX() >> 3, l.getLocalY() >> 3);
            if (!(chunk instanceof BuildRegionChunk)) {
                Scenery current = chunk.getLayer(l.getLocalX() & 7, l.getLocalY() & 7,
                        RegionChunk.sceneryLayer(object.getType()));
                if (current == object && current.isActive() && current.isRenderable()) return;
                if (current != null && current.isRenderable()) {
                    removeClippingFlagsFor(plane, l.getLocalX(), l.getLocalY(), current);
                    current.setActive(false);
                    if (current.getRestorePulse() != null) {
                        current.getRestorePulse().stop();
                        current.setRestorePulse(null);
                    }
                }
            }
        }
        flagScenery(plane, l.getLocalX(), l.getLocalY(), object, landscape, false);
    }

    /**
     * Flags a scenery on the plane's clipping flags.
     *
     * @param plane        The plane.
     * @param object       The object.
     * @param landscape    If we are adding this scenery permanent.
     * @param storeObjects If all objects should be stored (rather than just the objects with options).
     */
    public static void flagScenery(RegionPlane plane, int localX, int localY, Scenery object, boolean landscape, boolean storeObjects) {
        Region.load(plane.getRegion());
        SceneryDefinition def = object.getDefinition();
        object.setActive(true);
        boolean add = storeObjects || !landscape || def.hasActions();
        if (add) {
            addPlaneObject(plane, object, localX, localY, landscape, storeObjects);
        }

        if (!applyClippingFlagsFor(plane, localX, localY, object)) return;

        if (!storeObjects && !add && (!def.getChildObject(null).getName().equals("null"))) {
            addPlaneObject(plane, object, localX, localY, landscape, false);
        }
    }

    public static boolean applyClippingFlagsFor(RegionPlane plane, int localX, int localY, Scenery object) {
        return applyClippingFlagsFor(plane, localX, localY, object.getId(), object.getType(), object.getRotation(), object.getDefinition());
    }

    public static boolean applyClippingFlagsFor(RegionPlane plane, int localX, int localY, int objectId, int type, int rotation) {
        return applyClippingFlagsFor(plane, localX, localY, objectId, type, rotation, SceneryDefinition.forId(objectId));
    }

    private static boolean applyClippingFlagsFor(RegionPlane plane, int localX, int localY, int objectId, int type, int rotation, SceneryDefinition def) {
        RegionFlags.ClipSource source = new RegionFlags.ClipSource(plane.getRegion().getId(),
                plane.getPlane(), localX, localY, objectId, type, rotation);
        int sizeX;
        int sizeY;
        if (rotation % 2 == 0) {
            sizeX = def.sizeX;
            sizeY = def.sizeY;
        } else {
            sizeX = def.sizeY;
            sizeY = def.sizeX;
        }
        if (type == 22) { //Tile
            if (localX >= 0 && localX < 64 && localY >= 0 && localY < 64) {
                plane.getFlags().getLandscape()[localX][localY] = true;
            }
            if (def.interactable != 0 || def.clipType == 1 || def.secondBool) {
                if (def.clipType == 1) {
                    plane.getFlags().flagTileObject(localX, localY, source);
                    if (def.isProjectileClipped()) {
                        plane.getProjectileFlags().flagTileObject(localX, localY, source);
                    }
                }
            }
        } else if (type >= 9) { //Default objects
            if (def.clipType != 0) {
                plane.getFlags().flagSolidObject(localX, localY, sizeX, sizeY, def.projectileClipped, source);
                if (def.isProjectileClipped()) {
                    plane.getProjectileFlags().flagSolidObject(localX, localY, sizeX, sizeY, def.projectileClipped, source);
                }
            }
        } else if (type >= 0 && type <= 3) { //Doors/walls
            if (def.clipType != 0) {
                plane.getFlags().flagDoorObject(localX, localY, rotation, type, def.projectileClipped, source);
                if (def.isProjectileClipped()) {
                    plane.getProjectileFlags().flagDoorObject(localX, localY, rotation, type, def.projectileClipped, source);
                }
            }
        } else {
            return false;
        }
        return true;
    }

    /**
     * Adds an object to the region plane.
     *
     * @param plane     The region plane.
     * @param object    The object to add.
     * @param localX    The local x-coordinate.
     * @param localY    The local y-coordinate.
     * @param landscape The landscape.
     */
    private static void addPlaneObject(RegionPlane plane, Scenery object, int localX, int localY, boolean landscape, boolean storeAll) {
        if (landscape && !storeAll) {
            Scenery current = plane.getStaticObject(localX, localY);
            if (current != null && RegionChunk.sceneryLayer(current.getType()) == RegionChunk.sceneryLayer(object.getType()) && current.getDefinition().hasMorphOptions(!object.getDefinition().hasMorphOptions(false))) {
                return;
            }
        }
        plane.add(object, localX, localY, landscape && !storeAll);
    }

    /**
     * Removes a scenery.
     *
     * @param object The object.
     * @return The removed scenery.
     */
    public static Scenery removeScenery(Scenery object) {
        if (!object.isRenderable()) {
            return null;
        }
        RegionPlane plane = RegionManager.getRegionPlane(object.getLocation());
        BuildRegionChunk externalOwner = plane.resolveExternalOwner(object);
        if (externalOwner != null) {
            Scenery owned = externalOwner.findEquivalentExternal(object);
            if (owned == null || !owned.isRenderable()) return null;
            externalOwner.removeOwnedClippingOf(owned);
            externalOwner.remove(owned);
            object.setActive(false);
            return owned;
        }
        Region.load(plane.getRegion());
        int localX = object.getLocation().getLocalX();
        int localY = object.getLocation().getLocalY();
        Scenery current;
        RegionChunk regionChunk = plane.getRegionChunk(localX >> 3, localY >> 3);
        if (regionChunk instanceof BuildRegionChunk) {
            BuildRegionChunk chunk = (BuildRegionChunk) regionChunk;
            current = null;
            for (Scenery candidate : chunk.getObjects(localX & 7, localY & 7)) {
                if (candidate != null && candidate.isRenderable() && candidate.equals(object)) {
                    current = candidate;
                    if (candidate == object) break;
                }
            }
            if (current == null) return null;
            chunk.remove(current);
        } else {
            current = regionChunk.getLayer(localX & 7, localY & 7,
                    RegionChunk.sceneryLayer(object.getType()));
            if (current == null || !current.isRenderable() || !current.equals(object)) return null;
            if (current != object && object instanceof core.game.node.scenery.Constructed) return null;
            Scenery marker = new Scenery(0, current.getLocation(), current.getType(), current.getRotation());
            marker.setRenderable(false);
            regionChunk.storeLayer(localX & 7, localY & 7, marker);
        }
        current.setActive(false);
        object.setActive(false);
        removeClippingFlagsFor(plane, localX, localY, current);
        return current;
    }

    public static void removeClippingFlagsFor(RegionPlane plane, int localX, int localY, Scenery object) {
        removeClippingFlagsFor(plane, localX, localY, object.getId(), object.getType(), object.getRotation(), object.getDefinition());
    }

    public static void removeClippingFlagsFor(RegionPlane plane, int localX, int localY, int objectId, int type, int rotation) {
        removeClippingFlagsFor(plane, localX, localY, objectId, type, rotation, SceneryDefinition.forId(objectId));
    }

    private static void removeClippingFlagsFor(RegionPlane plane, int localX, int localY, int objectId, int type, int rotation, SceneryDefinition def) {
        RegionFlags.ClipSource source = new RegionFlags.ClipSource(plane.getRegion().getId(),
                plane.getPlane(), localX, localY, objectId, type, rotation);
        int sizeX;
        int sizeY;
        if (rotation % 2 == 0) {
            sizeX = def.sizeX;
            sizeY = def.sizeY;
        } else {
            sizeX = def.sizeY;
            sizeY = def.sizeX;
        }
        if (type == 22) { //Tile
            if (def.interactable != 0 || def.clipType == 1 || def.secondBool) {
                if (def.clipType == 1) {
                    plane.getFlags().unflagTileObject(localX, localY, source);
                    if (def.isProjectileClipped()) {
                        plane.getProjectileFlags().unflagTileObject(localX, localY, source);
                    }
                }
            }
        } else if (type >= 9) { //Default objects
            if (def.clipType != 0) {
                plane.getFlags().unflagSolidObject(localX, localY, sizeX, sizeY, def.projectileClipped, source);
                if (def.isProjectileClipped()) {
                    plane.getProjectileFlags().unflagSolidObject(localX, localY, sizeX, sizeY, def.projectileClipped, source);
                }
            }
        } else if (type >= 0 && type <= 3) { //Doors/walls
            if (def.clipType != 0) {
                plane.getFlags().unflagDoorObject(localX, localY, rotation, type, def.projectileClipped, source);
                if (def.isProjectileClipped()) {
                    plane.getProjectileFlags().unflagDoorObject(localX, localY, rotation, type, def.projectileClipped, source);
                }
            }
        }
    }
}
