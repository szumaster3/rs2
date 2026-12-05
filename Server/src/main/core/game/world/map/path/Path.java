package core.game.world.map.path;

import core.game.interaction.MovementPulse;
import core.game.node.entity.Entity;
import core.game.node.entity.impl.WalkingQueue;
import core.game.world.map.Point;
import core.game.world.map.path.bfs.StepValidator;
import core.game.world.map.path.bfs.collision.CollisionStrategies;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Represents a path.
 *
 * @author Emperor
 */
public class Path {

    /**
     * If the path was found.
     */
    private boolean successful;

    /**
     * If we have to move near the destination (as we can't reach it).
     */
    private boolean moveNear;

    /**
     * The points to walk.
     */
    private Deque<Point> points;

    /**
     * The live collision rules used to find this walking route.
     */
    private StepValidation stepValidation;

    void setStepValidation(int plane, StepValidator validator) {
        stepValidation = new StepValidation(plane, validator);
    }

    public StepValidation getStepValidation() {
        return stepValidation;
    }

    /**
     * Rechecks a route step against live clipping using the original collision supplier.
     */
    public static final class StepValidation {
        private final int plane;
        private final StepValidator validator;
        private MovementPulse movement;

        private StepValidation(int plane, StepValidator validator) {
            this.plane = plane;
            this.validator = validator;
        }

        /**
         * Associates queued steps with the task that planned them.
         */
        public void bindMovement(MovementPulse movement) {
            this.movement = movement;
        }

        public void notifyBlocked(boolean entityBlocked) {
            if (movement != null) {
                movement.onPathBlocked(this, entityBlocked);
            }
        }

        public boolean canTravel(int level, int x, int y, Point step, int size) {
            int dx = step.getDiffX();
            int dy = step.getDiffY();
            return level == plane && size > 0
                    && dx >= -1 && dx <= 1 && dy >= -1 && dy <= 1
                    && (dx != 0 || dy != 0)
                    && x + dx == step.getX() && y + dy == step.getY()
                    && validator.canTravel(plane, x, y, dx, dy, size, 0,
                            CollisionStrategies.INSTANCE.getNormal());
        }
    }

    /**
     * Constructs a new {@code Path} {@code Object}.
     */
    public Path() {
        this(new ArrayDeque<>());
    }

    /**
     * Constructs a path using the points produced by a pathfinder.
     *
     * @param points The points to walk.
     */
    Path(Deque<Point> points) {
        this.points = points;
    }

    /**
     * Walks this path without additional clipping checks during execution.
     *
     * @param entity The entity.
     */
    public void walk(Entity entity) {
        walk(entity, null);
    }

    /**
     * Walks a route while checking its collision rules before each queued step.
     * Paths without walking collision rules retain their original behaviour.
     */
    public void walkValidated(Entity entity) {
        walk(entity, stepValidation);
    }

    private void walk(Entity entity, StepValidation validation) {
        if (entity.getLocks().isMovementLocked()) {
            return;
        }
        WalkingQueue queue = entity.getWalkingQueue();
        queue.reset();
        for (Point step : points) {
            queue.addPath(step.getX(), step.getY(), validation);
        }
    }

    /**
     * Gets the successful.
     *
     * @return The successful.
     */
    public boolean isSuccessful() {
        return successful;
    }

    /**
     * Sets the successful.
     *
     * @param successful The successful to set.
     */
    public void setSuccessful(boolean successful) {
        this.successful = successful;
    }

    /**
     * Gets the points.
     *
     * @return The points.
     */
    public Deque<Point> getPoints() {
        return points;
    }

    /**
     * Sets the points.
     *
     * @param points The points to set.
     */
    public void setPoints(Deque<Point> points) {
        this.points = points;
    }

    /**
     * Gets the moveNear.
     *
     * @return The moveNear.
     */
    public boolean isMoveNear() {
        return moveNear;
    }

    /**
     * Sets the moveNear.
     *
     * @param moveNear The moveNear to set.
     */
    public void setMoveNear(boolean moveNear) {
        this.moveNear = moveNear;
    }
}