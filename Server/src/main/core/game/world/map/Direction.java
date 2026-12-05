package core.game.world.map;

import core.game.world.map.path.ClipMaskSupplier;
import core.game.world.map.path.bfs.flag.CollisionFlag;

/**
 * Represents a direction.
 *
 * @author Emperor
 */
public enum Direction {
    /**
     * 0   1   2
     *   \ | /
     * 3 - . - 4
     *   / | \
     * 5   6   7
     */

    /**
     * The north-west direction.
     */
    NORTH_WEST(-1, 1, 7, CollisionFlag.BLOCK_WEST, CollisionFlag.BLOCK_NORTH, CollisionFlag.BLOCK_NORTH_WEST),

    /**
     * The north direction.
     */
    NORTH(0, 1, 0, CollisionFlag.BLOCK_NORTH),

    /**
     * The north-east direction.
     */
    NORTH_EAST(1, 1, 4, CollisionFlag.BLOCK_EAST, CollisionFlag.BLOCK_NORTH, CollisionFlag.BLOCK_NORTH_EAST),

    /**
     * The west direction.
     */
    WEST(-1, 0, 3, CollisionFlag.BLOCK_WEST),

    /**
     * The east direction.
     */
    EAST(1, 0, 1, CollisionFlag.BLOCK_EAST),

    /**
     * The south-west direction.
     */
    SOUTH_WEST(-1, -1, 6, CollisionFlag.BLOCK_WEST, CollisionFlag.BLOCK_SOUTH, CollisionFlag.BLOCK_SOUTH_WEST),

    /**
     * The south direction.
     */
    SOUTH(0, -1, 2, CollisionFlag.BLOCK_SOUTH),

    /**
     * The south-east direction.
     */
    SOUTH_EAST(1, -1, 5, CollisionFlag.BLOCK_EAST, CollisionFlag.BLOCK_SOUTH, CollisionFlag.BLOCK_SOUTH_EAST);

    private static final Direction[] BY_VALUE = {
        NORTH, EAST, SOUTH, WEST, NORTH_EAST, SOUTH_EAST, SOUTH_WEST, NORTH_WEST
    };

    /**
     * The amounts of steps on the x-axis.
     */
    private final int stepX;

    /**
     * The amounts of steps on the y-axis.
     */
    private final int stepY;

    /**
     * The integer value.
     */
    private final int value;

    /**
     * The traversal flags.
     */
    private final int[] traversal;

    /**
     * The combined traversal mask for a single tile.
     */
    private final int traversalMask;

    /**
     * Constructs a new {@code Direction} {@code Object}.
     *
     * @param stepX     The x-offset to move a step.
     * @param stepY     The y-offset to move a step.
     * @param value     The direction value.
     * @param traversal The traversal flags.
     */
    Direction(int stepX, int stepY, int value, int... traversal) {
        this.stepX = stepX;
        this.stepY = stepY;
        this.value = value;
        this.traversal = traversal;
        this.traversalMask = traversal[traversal.length - 1];
    }

    /**
     * Gets the direction.
     *
     * @param rotation The int value.
     * @return The direction.
     */
    public static Direction get(int rotation) {
        if (rotation >= 0 && rotation < BY_VALUE.length) {
            return BY_VALUE[rotation];
        }
        throw new IllegalArgumentException("Invalid direction value - " + rotation);
    }

    /**
     * Gets the walk point for a direction. <br> The point will be the offset to
     * the location the node is facing.
     *
     * @param direction The direction.
     * @return The point.
     */
    public static Point getWalkPoint(Direction direction) {
        return new Point(direction.stepX, direction.stepY);
    }

    /**
     * Gets the direction.
     *
     * @param location The start location.
     * @param l        The end location.
     * @return The direction.
     */
    public static Direction getDirection(Location location, Location l) {
        return getDirection(l.getX() - location.getX(), l.getY() - location.getY());
    }

    /**
     * Gets the direction for movement.
     *
     * @param diffX The difference between 2 x-coordinates.
     * @param diffY The difference between 2 y-coordinates.
     * @return The direction.
     */
    public static Direction getDirection(int diffX, int diffY) {
        if (diffX < 0) {
            if (diffY < 0) {
                return SOUTH_WEST;
            } else if (diffY > 0) {
                return NORTH_WEST;
            }
            return WEST;
        } else if (diffX > 0) {
            if (diffY < 0) {
                return SOUTH_EAST;
            } else if (diffY > 0) {
                return NORTH_EAST;
            }
            return EAST;
        }
        if (diffY < 0) {
            return SOUTH;
        }
        return NORTH;
    }

    /**
     * Gets the direction for the given walking flag.
     *
     * @param walkingFlag The walking flag.
     * @param rotation    The rotation.
     * @return The direction, or null if the walk flag was 0.
     */
    public static Direction forWalkFlag(int walkingFlag, int rotation) {
        if (rotation != 0) {
            walkingFlag = (walkingFlag << rotation & 0xf) + (walkingFlag >> 4 - rotation);
        }
        if (walkingFlag > 0) {
            if ((walkingFlag & 0x8) == 0) {
                return Direction.WEST;
            }
            if ((walkingFlag & 0x2) == 0) {
                return Direction.EAST;
            }
            if ((walkingFlag & 0x4) == 0) {
                return Direction.SOUTH;
            }
            if ((walkingFlag & 0x1) == 0) {
                return Direction.NORTH;
            }
        }
        return null;
    }

    /**
     * Gets the opposite dir.
     *
     * @return the direction.
     */
    public Direction getOpposite() {
        return getDirection(-stepX, -stepY);
    }

    /**
     * Gets the most logical direction.
     *
     * @param location The start location.
     * @param l        The end location.
     * @return The most logical direction.
     */
    public static Direction getLogicalDirection(Location location, Location l) {
        int offsetX = Math.abs(l.getX() - location.getX());
        int offsetY = Math.abs(l.getY() - location.getY());
        if (offsetX > offsetY) {
            if (l.getX() > location.getX()) {
                return Direction.EAST;
            } else {
                return Direction.WEST;
            }
        } else if (l.getY() < location.getY()) {
            return Direction.SOUTH;
        }
        return Direction.NORTH;
    }

    /**
     * Method used to go to clue the anme.
     *
     * @param direction the direction.
     * @return the name.
     */
    public String toName(Direction direction) {
        return direction.name().toLowerCase();
    }

    /**
     * Method used to get the direction to an integer.
     *
     * @return the integer.
     */
    public int toInteger() {
        return value;
    }

    /**
     * Converts a legacy scenery direction to the two-bit rotation sent to the client.
     * The labels match the original XML and scenery replacement API.
     */
    public int toSceneryRotation() {
        switch (this) {
            case NORTH_WEST:
            case EAST:
                return 0;
            case NORTH:
            case SOUTH_WEST:
                return 1;
            case NORTH_EAST:
            case SOUTH:
                return 2;
            case WEST:
            case SOUTH_EAST:
                return 3;
        }
        throw new AssertionError(this);
    }

    /**
     * Gets the stepX.
     *
     * @return The stepX.
     */
    public int getStepX() {
        return stepX;
    }

    /**
     * Gets the stepY.
     *
     * @return The stepY.
     */
    public int getStepY() {
        return stepY;
    }

    /**
     * Checks if traversal is permitted for this direction.
     *
     * @param l The location.
     * @return {@code True} if so.
     */
    public boolean canMove(Location l) {
        int flag = RegionManager.getClippingFlag(l.getZ(), l.getX(), l.getY());
        return (flag & traversalMask) == 0;
    }

    public boolean canMoveFrom(int z, int x, int y, ClipMaskSupplier clipMaskSupplier) {
        int dx, dy;
        boolean ret = true;
        for (int f : traversal) {
            switch (f) {
                case CollisionFlag.BLOCK_NORTH:
                    dx = 0;
                    dy = 1;
                    break; // north
                case CollisionFlag.BLOCK_EAST:
                    dx = 1;
                    dy = 0;
                    break; // east
                case CollisionFlag.BLOCK_NORTH_EAST:
                    dx = 1;
                    dy = 1;
                    break; // northeast
                case CollisionFlag.BLOCK_SOUTH:
                    dx = 0;
                    dy = -1;
                    break; // south
                case CollisionFlag.BLOCK_SOUTH_EAST:
                    dx = 1;
                    dy = -1;
                    break; // southeast
                case CollisionFlag.BLOCK_WEST:
                    dx = -1;
                    dy = 0;
                    break; // west
                case CollisionFlag.BLOCK_SOUTH_WEST:
                    dx = -1;
                    dy = -1;
                    break; // southwest
                case CollisionFlag.BLOCK_NORTH_WEST:
                    dx = -1;
                    dy = 1;
                    break; // northwest
                default:
                    return false;
            }
            int flag = clipMaskSupplier.getClippingFlag(z, x + dx, y + dy);
            if ((flag & f) != 0) {
                ret = false;
            }
        }
        return ret;
    }
}
