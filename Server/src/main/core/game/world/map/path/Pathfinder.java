package core.game.world.map.path;

import core.game.node.Node;
import core.game.node.entity.Entity;
import core.game.node.entity.npc.NPC;
import core.game.node.item.GroundItem;
import core.game.node.scenery.Scenery;
import core.game.world.map.Direction;
import core.game.world.map.Location;
import core.game.world.map.RegionManager;
import core.game.world.map.path.bfs.StepValidator;
import core.game.world.map.path.bfs.bound.RectangleBoundaryUtils;
import core.game.world.map.path.bfs.bound.RectangularBoundaryKt;
import core.game.world.map.path.bfs.bound.WallBoundaryKt;
import core.game.world.map.path.bfs.bound.WallDecorationBoundaryKt;
import core.game.world.map.path.bfs.flag.CollisionFlag;

public abstract class Pathfinder {
    /** Encoded route type for a non-overlapping entity target. */
    static final int ENTITY_TARGET_TYPE = -1;

    public static final int PREVENT_NORTH = CollisionFlag.BLOCK_NORTH;
    public static final int PREVENT_EAST = CollisionFlag.BLOCK_EAST;
    public static final int PREVENT_NORTHEAST = CollisionFlag.BLOCK_NORTH_EAST;
    public static final int PREVENT_SOUTH = CollisionFlag.BLOCK_SOUTH;
    public static final int PREVENT_SOUTHEAST = CollisionFlag.BLOCK_SOUTH_EAST;
    public static final int PREVENT_WEST = CollisionFlag.BLOCK_WEST;
    public static final int PREVENT_SOUTHWEST = CollisionFlag.BLOCK_SOUTH_WEST;
    public static final int PREVENT_NORTHWEST = CollisionFlag.BLOCK_NORTH_WEST;


    /**
     * The smart path finder.
     */
    public static final BfsPathfinder SMART = new BfsPathfinder();

    /**
     * The dumb path finder.
     */
    public static final Pathfinder DUMB = new DirectPathfinder(false);

    /**
     * The projectile path finder.
     */
    public static final Pathfinder PROJECTILE = new DirectPathfinder(true);

    /**
     * The south direction flag.
     */
    public static final int SOUTH_FLAG = 0x1;

    /**
     * The west direction flag.
     */
    public static final int WEST_FLAG = 0x2;

    /**
     * The north direction flag.
     */
    public static final int NORTH_FLAG = 0x4;

    /**
     * The east direction flag.
     */
    public static final int EAST_FLAG = 0x8;

    /**
     * The south-west direction flag.
     */
    public static final int SOUTH_WEST_FLAG = SOUTH_FLAG | WEST_FLAG;

    /**
     * The north-west direction flag.
     */
    public static final int NORTH_WEST_FLAG = NORTH_FLAG | WEST_FLAG;

    /**
     * The south-east direction flag.
     */
    public static final int SOUTH_EAST_FLAG = SOUTH_FLAG | EAST_FLAG;

    /**
     * The north-east direction flag.
     */
    public static final int NORTH_EAST_FLAG = NORTH_FLAG | EAST_FLAG;

    public static int flagForDirection(Direction d) {
        switch (d) {
            case NORTH_WEST:
                return NORTH_WEST_FLAG;
            case NORTH:
                return NORTH_FLAG;
            case NORTH_EAST:
                return NORTH_EAST_FLAG;
            case WEST:
                return WEST_FLAG;
            case EAST:
                return EAST_FLAG;
            case SOUTH_WEST:
                return SOUTH_WEST_FLAG;
            case SOUTH:
                return SOUTH_FLAG;
            case SOUTH_EAST:
                return SOUTH_EAST_FLAG;
            default:
                return 0;
        }
    }

    /**
     * Finds a path from the location to the end location.
     *
     * @param location    The start location.
     * @param size        The mover size.
     * @param end         The end location.
     * @param sizeX       The x-size of the destination node.
     * @param sizeY       The y-size of the destination node.
     * @param rotation    The object rotation.
     * @param type        The object type.
     * @param walkingFlag The object walking flag.
     * @param near        If we should find the nearest location if a path can't be
     *                    found.
     * @return The path.
     */
    public abstract Path find(Location location, int size, Location end, int sizeX, int sizeY, int rotation, int type, int walkingFlag, boolean near, ClipMaskSupplier clipMaskSupplier);

    /**
     * Finds a path from the start location to the end location.
     *
     * @param mover       The moving entity.
     * @param destination The destination node.
     * @return The path.
     */
    public static Path find(Entity mover, Node destination) {
        return find(mover, destination, true, SMART);
    }

    /**
     * Finds a path from the start location to the end location.
     *
     * @param mover       The moving entity.
     * @param destination The destination node.
     * @param near        If we should move near the end location, if we can't reach
     *                    it.
     * @param finder      The pathfinder to use.
     * @return The path.
     */
    public static Path find(Entity mover, Node destination, boolean near, Pathfinder finder) {
        return find(mover.getLocation(), mover.size(), destination, near, finder, clippingSupplier(mover));
    }

    private static ClipMaskSupplier clippingSupplier(Entity mover) {
        ClipMaskSupplier supplier = null;
        if (mover instanceof NPC) {
            NPC npc = (NPC) mover;
            supplier = npc.behavior.getClippingSupplier(npc);
        }
        return supplier != null ? supplier : WorldClipMaskSupplier.INSTANCE;
    }

    /**
     * Finds a replacement BFS route around NPCs that block the mover without changing live clipping.
     */
    public static Path findAvoidingEntities(Entity mover, Node destination, boolean near, Pathfinder finder) {
        ClipMaskSupplier supplier = clippingSupplier(mover);
        if (!(finder instanceof BfsPathfinder)) {
            return find(mover, destination, near, finder, supplier);
        }
        Location start = mover.getLocation();
        ClipMaskSupplier detour = EntityCollision.movementDetourSupplier(mover, supplier);
        Path path = find(start, mover.size(), destination, near, finder, detour);
        if (detour != supplier && path.getStepValidation() != null) {
            // The snapshot is for planning only; execution must use the live collision supplier.
            path.setStepValidation(start.getZ(), new StepValidator(supplier));
        }
        return path;
    }

    public static Path findWater(Entity mover, Node destination, boolean near, Pathfinder finder) {
        return find(mover.getLocation(), mover.size(), destination, near, finder, RegionManager::getWaterClipFlag);
    }

    public static Path find(Entity mover, Node destination, boolean near, Pathfinder finder, ClipMaskSupplier clipMaskSupplier) {
        return find(mover.getLocation(), mover.size(), destination, near, finder, clipMaskSupplier);
    }

    /**
     * Finds a path from the start location to the end location.
     *
     * @param destination The destination node.
     * @return The path.
     */
    public static Path find(Location start, Node destination) {
        return find(start, destination, true, SMART);
    }

    public static Path find(Location start, Node destination, int moverSize) {
        return find(start, moverSize, destination, true, SMART, WorldClipMaskSupplier.INSTANCE);
    }

    /**
     * Finds a path from the start location to the end location.
     *
     * @param destination The destination node.
     * @param near        If we should move near the end location, if we can't reach
     *                    it.
     * @param finder      The pathfinder to use.
     * @return The path.
     */
    public static Path find(Location start, Node destination, boolean near, Pathfinder finder) {
        return find(start, 1, destination, near, finder, WorldClipMaskSupplier.INSTANCE);
    }

    /**
     * Finds a path from the start location to the end location.
     *
     * @param destination The destination node.
     * @param near        If we should move near the end location, if we can't reach
     *                    it.
     * @param finder      The pathfinder to use.
     * @return The path.
     */
    public static Path find(Location start, int moverSize, Node destination, boolean near, Pathfinder finder, ClipMaskSupplier clipMaskSupplier) {
        if (destination instanceof Scenery) {
            Scenery object = (Scenery) destination;
            int type = object.getType();
            int rotation = object.getRotation();
            if (type == 10 || type == 11 || type == 22) {
                int sizeX = object.getDefinition().sizeX;
                int sizeY = object.getDefinition().sizeY;
                if (rotation % 2 != 0) {
                    sizeX = object.getDefinition().sizeY;
                    sizeY = object.getDefinition().sizeX;
                }
                int walkingFlag = object.getDefinition().getWalkingFlag();
                if (rotation != 0) {
                    walkingFlag = (walkingFlag << rotation & 0xf) + (walkingFlag >> 4 - rotation);
                }
                return finder.find(start, moverSize, destination.getLocation(), sizeX, sizeY, 0, 0, walkingFlag, near, clipMaskSupplier);
            }
            return finder.find(start, moverSize, destination.getLocation(), 0, 0, rotation, 1 + type, 0, near, clipMaskSupplier);
        }
        int size = 0;
        if (destination instanceof Entity) {
            size = destination.size();
            if (finder instanceof BfsPathfinder) {
                return finder.find(start, moverSize, destination.getLocation(), size, size, 0, ENTITY_TARGET_TYPE, 0, near, clipMaskSupplier);
            }
        } else if (destination instanceof GroundItem && !RegionManager.isTeleportPermitted(destination.getLocation())) {
            size = 1;
        }
        return finder.find(start, moverSize, destination.getLocation(), size, size, 0, 0, 0, near, clipMaskSupplier);
    }

    /**
     * Checks if interaction with decoration is possible.
     *
     * @param curX     The current x-coordinate in viewport.
     * @param curY     The current y-coordinate in viewport.
     * @param size     The mover size.
     * @param destX    The destination x-coordinate in viewport.
     * @param destY    The destination y-coordinate in viewport.
     * @param type     The object type.
     * @param rotation The object rotation.
     * @return {@code True} if so.
     */
    public static boolean canDecorationInteract(int curX, int curY, int size, int destX, int destY, int rotation, int type, int z, ClipMaskSupplier clipMaskSupplier) {
        return WallDecorationBoundaryKt.reachWallDeco(clipMaskSupplier, curX, curY, z, destX, destY, size, type, rotation);
    }

    /**
     * Checks if interaction with a door is possible.
     *
     * @param curX     The current x-coordinate in viewport.
     * @param curY     The current y-coordinate in viewport.
     * @param size     The mover size.
     * @param destX    The destination x-coordinate in viewport.
     * @param destY    The destination y-coordinate in viewport.
     * @param type     The object type.
     * @param rotation The object rotation.
     * @return {@code True} if so.
     */
    public static boolean canDoorInteract(int curX, int curY, int size, int destX, int destY, int type, int rotation, int z, ClipMaskSupplier clipMaskSupplier) {
        return WallBoundaryKt.reachWall(clipMaskSupplier, curX, curY, z, destX, destY, size, type, rotation);
    }

    /**
     * Checks if the mover is standing on the destination.
     *
     * @param x          The current x-location (in viewport).
     * @param y          The current y-location (in viewport).
     * @param moverSizeX The mover x size.
     * @param moverSizeY The mover y size.
     * @param destX      The destination x-location in viewport.
     * @param destY      The destination y-location in viewport.
     * @param sizeX      The destination node x-size.
     * @param sizeY      The destination node y-size.
     * @return {@code True} if so.
     */
    public static boolean isStandingIn(int x, int y, int moverSizeX, int moverSizeY, int destX, int destY, int sizeX, int sizeY) {
        return RectangleBoundaryUtils.INSTANCE.collides(x, y, destX, destY, moverSizeX, moverSizeY, sizeX, sizeY);
    }

    /**
     * Checks if interaction is possible from the current location.
     *
     * @param x         The current x-location (in viewport).
     * @param y         The current y-location (in viewport).
     * @param moverSize The mover size.
     * @param destX     The destination x-location in viewport.
     * @param destY     The destination y-location in viewport.
     * @param sizeX     The destination node x-size.
     * @param sizeY     The destination node y-size.
     * @param walkFlag  The walking flag.
     * @return {@code True} if so.
     */
    public static boolean canInteract(int x, int y, int moverSize, int destX, int destY, int sizeX, int sizeY, int walkFlag, int z, ClipMaskSupplier clipMaskSupplier) {
        return RectangularBoundaryKt.reachRectangle(clipMaskSupplier, x, y, z, walkFlag, destX, destY, moverSize, sizeX, sizeY);
    }

    /**
     * Checks if interaction is possible from the current location.
     *
     * @param destX The destination x-location in viewport.
     * @param destY The destination y-location in viewport.
     * @param sizeX The destination node x-size.
     * @param sizeY The destination node y-size.
     * @return {@code True} if so.
     */
    public static boolean canInteractSized(int curX, int curY, int moverSizeX, int moverSizeY, int destX, int destY, int sizeX, int sizeY, int walkingFlag, int z) {
        return RectangleBoundaryUtils.INSTANCE.reachRectangleN(WorldClipMaskSupplier.INSTANCE, curX, curY, z, walkingFlag,
                destX, destY, moverSizeX, moverSizeY, sizeX, sizeY);
    }
}
