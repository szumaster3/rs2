package core.game.interaction;

import core.api.utils.Vector;
import core.game.node.Node;
import core.game.node.entity.Entity;
import core.game.node.entity.impl.WalkingQueue;
import core.game.node.entity.npc.NPC;
import core.game.node.entity.npc.NPCBehavior;
import core.game.node.entity.player.Player;
import core.game.system.task.Pulse;
import core.game.world.map.Direction;
import core.game.world.map.Location;
import core.game.world.map.Point;
import core.game.world.map.RegionManager;
import core.game.world.map.path.BfsPathfinder;
import core.game.world.map.path.Path;
import core.game.world.map.path.Pathfinder;
import core.net.packet.PacketRepository;
import core.net.packet.out.Encoders578;
import core.net.packet.out.PacketContext.PlayerContext;
import kotlin.jvm.functions.Function2;

import java.util.Deque;

import static core.api.ContentAPIKt.*;

/**
 * Handles a movement task.
 *
 * @author Emperor
 */
public abstract class MovementPulse extends Pulse {

    /**
     * The moving entity.
     */
    protected Entity mover;

    /**
     * The destination node.
     */
    protected Node destination;

    /**
     * The destination's last location.
     */
    private Location last;

    /**
     * The pathfinder.
     */
    private Pathfinder pathfinder;

    /**
     * If running should be forced.
     */
    private boolean forceRun;
    private boolean interactionRun;

    /** The native interaction modifier belongs to this movement, not to the persistent run toggle. */
    public void enableInteractionRun() {
        interactionRun = true;
        forceRun = true;
        if (mover.currentMovement == this && mover.getWalkingQueue().hasPath()) {
            mover.getWalkingQueue().setRunning(true);
        }
    }

    /**
     * The option handler.
     */
    private OptionHandler optionHandler;

    /**
     * The use with handler.
     */
    private UseWithHandler useHandler;

    /**
     * The destination flag.
     */
    private DestinationFlag destinationFlag;

    /**
     * The location to interact from.
     */
    private Location interactLocation;

    /**
     * If the path couldn't be fully found.
     */
    private boolean near;

    private Function2<Entity, Node, Location> overrideMethod;

    private Location previousLoc;
    private int previousEntityReachSize;

    private Path.StepValidation queuedValidation;
    private boolean replanPending;
    private boolean avoidEntitiesOnRetry;
    private boolean retryUsed;
    private boolean routeExhausted;
    private Location retryTarget;

    /**
     * Scripted movement can retain its original queue execution behaviour.
     */
    protected boolean shouldRevalidateSteps() {
        return true;
    }

    /**
     * Replans an interrupted route rather than reusing its previous interaction tile.
     */
    public void onPathBlocked(Path.StepValidation validation) {
        onPathBlocked(validation, false);
    }

    public void onPathBlocked(Path.StepValidation validation, boolean entityBlocked) {
        if (validation == null || queuedValidation != validation) {
            return;
        }
        queuedValidation = null;
        previousLoc = null;
        interactLocation = null;
        usingTruncatedPath = false;
        Location target = destination == null ? null : destination.getLocation();
        if (target == null) {
            exhaustRoute();
            return;
        }
        if (retryTarget == null || !retryTarget.equals(target)) {
            resetRetry();
            retryTarget = Location.create(target);
        }
        if (retryUsed) {
            exhaustRoute();
            return;
        }
        retryUsed = true;
        replanPending = true;
        avoidEntitiesOnRetry = entityBlocked;
    }

    private void exhaustRoute() {
        replanPending = false;
        avoidEntitiesOnRetry = false;
        routeExhausted = true;
        interactLocation = null;
        previousLoc = null;
    }

    private void resetRetry() {
        replanPending = false;
        avoidEntitiesOnRetry = false;
        retryUsed = false;
        routeExhausted = false;
        retryTarget = null;
    }

    /**
     * Constructs a new {@code MovementPulse} {@code Object}.
     *
     * @param mover       The moving entity.
     * @param destination The destination node.
     */
    public MovementPulse(Entity mover, Node destination) {
        this(mover, destination, null, false);
    }

    /**
     * Constructs a new {@code MovementPulse} {@code Object}.
     *
     * @param mover       The moving entity.
     * @param destination The destination node.
     * @param forceRun    If the entity is forced to run.
     */
    public MovementPulse(Entity mover, Node destination, boolean forceRun) {
        this(mover, destination, null, forceRun);
    }

    /**
     * Constructs a new {@code MovementPulse} {@code Object}.
     *
     * @param mover       The moving entity.
     * @param destination The destination node.
     * @param pathfinder  The pathfinder to use.
     */
    public MovementPulse(Entity mover, Node destination, Pathfinder pathfinder) {
        this(mover, destination, pathfinder, false);
    }

    /**
     * Constructs a new {@code MovementPulse} {@code Object}.
     *
     * @param mover         The moving entity.
     * @param destination   The destination node.
     * @param optionHandler The option handler used.
     */
    public MovementPulse(Entity mover, Node destination, OptionHandler optionHandler) {
        this(mover, destination, null, false);
        this.optionHandler = optionHandler;
    }

    /**
     * Constructs a new {@code MovementPulse} {@code Object}.
     *
     * @param mover       The moving entity.
     * @param destination The destination node.
     * @param useHandler  The use with handler used.
     */
    public MovementPulse(Entity mover, Node destination, UseWithHandler useHandler) {
        this(mover, destination, null, false);
        this.useHandler = useHandler;
    }

    /**
     * Constructs a new {@code MovementPulse} {@code Object}.
     *
     * @param mover           The moving entity.
     * @param destination     The destination node.
     * @param destinationFlag The destination flag.
     */
    public MovementPulse(Entity mover, Node destination, DestinationFlag destinationFlag) {
        this(mover, destination, null, false);
        this.destinationFlag = destinationFlag;
    }

    public MovementPulse(Entity mover, Node destination, DestinationFlag destinationFlag, Function2<Entity, Node, Location> method) {
        this(mover, destination, null, false);
        this.destinationFlag = destinationFlag;
        this.overrideMethod = method;
    }

    /**
     * Constructs a new {@code MovementPulse} {@code Object}.
     *
     * @param mover       The moving entity.
     * @param destination The destination node.
     * @param pathfinder  The pathfinder to use.
     * @param forceRun    If the entity is forced to run.
     */
    public MovementPulse(Entity mover, Node destination, Pathfinder pathfinder, boolean forceRun) {
        super(1, mover, destination);
        this.mover = mover;
        this.destination = destination;
        if (pathfinder == null) {
            if (mover instanceof Player) {
                this.pathfinder = Pathfinder.SMART;
            } else if (mover instanceof NPC) {
                NPC npc = (NPC) mover;
                NPCBehavior behavior = npc.behavior;
                Pathfinder pf = behavior != null ? behavior.getPathfinderOverride(npc) : null;
                this.pathfinder = pf != null ? pf : Pathfinder.DUMB;
            } else {
                this.pathfinder = Pathfinder.DUMB;
            }
        } else {
            this.pathfinder = pathfinder;
        }
        this.forceRun = forceRun;

        if (destination instanceof NPC || destination instanceof Player)
            destinationFlag = DestinationFlag.ENTITY;

        if (mover.currentMovement != null) {
            mover.currentMovement.stop();
            mover.getWalkingQueue().reset();
        }
        mover.currentMovement = this;
    }

    private void clearInferiorScripts() {
        mover.scripts.removeWeakScripts();
        mover.scripts.removeNormalScripts();
    }

    @Override
    public boolean update() {
        if (!mover.getViewport().getRegion().isActive())
            return false;

        if (!isRunning()) return true;

        if (!validate()) {
            stop();
            return true;
        }

        clearInferiorScripts();

        mover.face(null);
        updatePath();
        if (routeExhausted) {
            if (mover instanceof Player) {
                ((Player) mover).getPacketDispatch().sendMessage("I can't reach that.");
                PacketRepository.send(Encoders578.CLEAR_MINIMAP_FLAG, new PlayerContext((Player) mover));
            }
            stop();
            return true;
        }

        if (tryInteract()) {
            stop();
            return true;
        }

        return false;
    }

    private boolean tryInteract() {
        Location ml = mover.getLocation();
        // Allow being within 1 square of moving entities to interact with them.
        int radius = destination instanceof Entity && ((Entity) destination).getWalkingQueue().hasPath() ? 1 : 0;
        if (routeExhausted || replanPending || interactLocation == null)
            return false;
        if (Math.max(Math.abs(ml.getX() - interactLocation.getX()), Math.abs(ml.getY() - interactLocation.getY())) <= radius) {
            try {
                if (near || pulse()) {
                    if (mover instanceof Player) {
                        if (near) {
                            ((Player) mover).getPacketDispatch().sendMessage("I can't reach that.");
                        }
                        PacketRepository.send(Encoders578.CLEAR_MINIMAP_FLAG, new PlayerContext((Player) mover));
                    }
                    stop();
                    return true;
                }
            } catch (Exception e) {
                e.printStackTrace();
                stop();
            }
        }
        return false;
    }

    private boolean validate() {
        if (mover == null || destination == null || mover.getViewport().getRegion() == null || hasInactiveNode()) {
            return false;
        }
        return isRunning();
    }

    @Override
    public void stop() {
        super.stop();
        queuedValidation = null;
        resetRetry();
        if (interactionRun && mover.currentMovement == this) mover.getWalkingQueue().setRunning(false);
        if (destination instanceof Entity) {
            mover.face(null);
        }
        last = null;
    }

    /**
     * Finds a path to the destination, if necessary.
     */
    private boolean usingTruncatedPath = false;
    private boolean isMoveNearSet = false;

    public void updatePath() {
        if (mover instanceof NPC && mover.asNpc().isNeverWalks()) {
            return;
        }
        if (destination == null || destination.getLocation() == null) {
            return;
        }

        if (retryTarget != null && !retryTarget.equals(destination.getLocation())) {
            resetRetry();
        }
        if (routeExhausted) return;

        // Ordinary stationary entity interactions can search every accessible edge.
        // Explicit destinations, script-owned approach tiles and moving targets retain their own routing.
        boolean entityReach = usesEntityReach();
        Location loc = null;
        if (!entityReach) {
            if (optionHandler != null) {
                loc = optionHandler.getDestination(mover, destination);
            } else if (useHandler != null) {
                loc = useHandler.getDestination((Player) mover, destination);
            } else if (isInsideEntity(mover.getLocation())) {
                loc = findBorderLocation();
            }

            if (loc == null && destinationFlag != null && overrideMethod == null) {
                loc = destinationFlag.getDestination(mover, destination);
            } else if (loc == null && overrideMethod != null) {
                loc = overrideMethod.invoke(mover, destination);
                if (loc == destination.getLocation() && destinationFlag != null)
                    loc = destinationFlag.getDestination(mover, destination);
                else if (loc == destination.getLocation()) loc = null;
            }

            if (destination instanceof NPC && mover.getProperties().getCombatPulse().getVictim() != destination)
                loc = checkForEntityPathInterrupt(loc != null ? loc : destination.getLocation());
        }
        Location routeDestination = entityReach ? destination.getLocation() : loc;
        int entityReachSize = entityReach ? destination.size() : 0;

        if (interactLocation == null)
            interactLocation = loc;

        if (replanPending || destination instanceof Entity || interactLocation == null || (mover.getWalkingQueue().getQueue().size() <= 1 && interactLocation.getDistance(mover.getLocation()) > 0) || (usingTruncatedPath && destination.getLocation().getDistance(mover.getLocation()) < 14)) {
            if (!checkAllowMovement())
                return;
            if (destination instanceof Entity && previousLoc != null && previousLoc.equals(routeDestination)
                    && previousEntityReachSize == entityReachSize && mover.getWalkingQueue().hasPath())
                return;

            Location truncated = truncatedLocationOrNull(mover, loc != null ? loc : destination.getLocation());
            usingTruncatedPath = truncated != null;
            Node target = usingTruncatedPath ? truncated : (loc != null ? loc : destination);
            Path path = replanPending && avoidEntitiesOnRetry
                    ? Pathfinder.findAvoidingEntities(mover, target, true, pathfinder)
                    : Pathfinder.find(mover, target, true, pathfinder);
            if (!usingTruncatedPath) {
                interactLocation = null;
            }
            near = !path.isSuccessful() || path.isMoveNear();

            Deque<Point> points = path.getPoints();
            if (replanPending) {
                Location current = mover.getLocation();
                Point end = points.peekLast();
                boolean noProgress = end == null || (end.getX() == current.getX() && end.getY() == current.getY());
                if (noProgress && (near || usingTruncatedPath)) {
                    exhaustRoute();
                    return;
                }
                if (points.isEmpty()) {
                    interactLocation = current;
                }
            }
            replanPending = false;
            avoidEntitiesOnRetry = false;
            if (!points.isEmpty()) {
                WalkingQueue queue = mover.getWalkingQueue();
                if (forceRun) {
                    queue.reset(forceRun);
                } else {
                    queue.reset();
                }
                queuedValidation = shouldRevalidateSteps() ? path.getStepValidation() : null;
                if (queuedValidation != null) {
                    queuedValidation.bindMovement(this);
                }
                int size = points.size();
                for (int i = 0; i < size; i++) {
                    Point point = points.pop();
                    queue.addPath(point.getX(), point.getY(), queuedValidation);
                    if (destination instanceof Entity) {
                        mover.face((Entity) destination);
                    } else {
                        mover.face(null);
                    }

                    if (i == size - 1 && interactLocation == null)
                        interactLocation = Location.create(point.getX(), point.getY(), mover.getLocation().getZ());
                }
            }
            previousLoc = entityReach ? Location.create(routeDestination) : loc;
            previousEntityReachSize = entityReachSize;
        }
        last = destination.getLocation();
        if (mover instanceof Player && mover.getAttribute("draw-intersect", false)) {
            clearHintIcon((Player) mover);
            registerHintIcon((Player) mover, interactLocation, 5);
        }
    }

    /**
     * Uses footprint reach for ordinary BFS interactions with stationary entities.
     * Combat, following, scripted approach locations and moving targets use their own destination rules.
     */
    private boolean usesEntityReach() {
        if (!(pathfinder instanceof BfsPathfinder) || !(destination instanceof Entity)
                || destinationFlag != DestinationFlag.ENTITY || optionHandler != null || useHandler != null
                || overrideMethod != null || mover.scripts.getTargetDestination() != null
                || mover.getProperties().getCombatPulse().getVictim() == destination || !shouldRevalidateSteps()) {
            return false;
        }
        WalkingQueue targetQueue = ((Entity) destination).getWalkingQueue();
        return !targetQueue.hasPath() && !targetQueue.isMoving();
    }

    private boolean checkAllowMovement() {
        boolean canMove = true;
        if (destination instanceof Entity) {
            Entity e = (Entity) destination;
            Location l = e.getLocation();
            Deque<Point> npcPath = e.getWalkingQueue().getQueue();
            if (e.getWalkingQueue().hasPath() && e.getProperties().getCombatPulse().isRunning() && e.getProperties().getCombatPulse().getVictim() == mover)
                canMove = false;
            if (!canMove) { //If we normally shouldn't move, but the NPC's pathfinding is not letting them move, then move.
                if (npcPath.size() == 1) {
                    Point pathElement = npcPath.peek();
                    if (pathElement.getX() == l.getX() && pathElement.getY() == l.getY())
                        canMove = true;
                }
            }
        }
        return canMove;
    }

    private Location checkForEntityPathInterrupt(Location loc) {
        Location ml = mover.getLocation();
        Location dl = destination.getLocation();
        // Lead the target if they're walking/running, unless they're already within interaction range
        if (loc != null && destination instanceof Entity) {
            WalkingQueue wq = ((Entity) destination).getWalkingQueue();
            if (wq.hasPath()) {
                Point[] points = wq.getQueue().toArray(new Point[0]);
                if (points.length > 0) {
                    Point p = points[0];
                    Point predictiveIntersection = null;
                    for (int i = 0; i < points.length; i++) {
                        Location closestBorder = getClosestBorderToPoint(points[i], loc.getZ());

                        if (!RegionManager.isTeleportPermitted(closestBorder)) { // A nasty hack to discard invalid intersection points
                            continue;
                        }
                        int moverDist = Math.max(Math.abs(ml.getX() - closestBorder.getX()), Math.abs(ml.getY() - closestBorder.getY()));
                        int stepsPerTick = mover.getWalkingQueue().isRunning() ? 2 : 1;
                        // An intersection at zero distance is reachable even with less than one tick available.
                        if (predictiveIntersection == null && (long) moverDist * stepsPerTick <= i + 1L) {
                            predictiveIntersection = points[i];
                            break;
                        }
                        // Otherwise, we target the farthest point along target's planned movement that's within 1 tick's running,
                        // this ensures the player will run to catch up to the target if able.
                        if (moverDist <= 2) {
                            p = points[i];
                        }
                    }
                    if (predictiveIntersection != null)
                        p = predictiveIntersection;

                    Location endLoc = getClosestBorderToPoint(p, loc.getZ());

                    if (!RegionManager.isTeleportPermitted(endLoc)) { // Basically a prayer
                        return loc;
                    }
                    return endLoc;
                }
            }
        }
        return loc;
    }

    private Location getClosestBorderToPoint(Point p, int plane) {
        Vector pathDiff = Vector.betweenLocs(destination.getLocation(), Location.create(p.getX(), p.getY(), plane));
        Location predictedCenterPos = (destination.getMathematicalCenter().plus(pathDiff)).toLocation(plane);
        Vector toPlayerNormalized = Vector.betweenLocs(predictedCenterPos, mover.getCenterLocation()).normalized();
        return predictedCenterPos.transform(toPlayerNormalized.times(destination.size() + 1));
    }


    private Location findBorderLocation() {
        return findBorderLocation(destination.getLocation());
    }

    /**
     * Finds the closest location next to the node.
     *
     * @return The location to walk to.
     */
    private Location findBorderLocation(Location centerDestLoc) {
        int size = destination.size();
        Location centerDest = centerDestLoc.transform(size >> 1, size >> 1, 0);
        Location center = mover.getLocation().transform(mover.size() >> 1, mover.size() >> 1, 0);
        Direction direction = Direction.getLogicalDirection(centerDest, center);
        Location delta = Location.getDelta(centerDestLoc, mover.getLocation());
        main:
        for (int i = 0; i < 4; i++) {
            int amount = 0;
            switch (direction) {
                case NORTH:
                    amount = size - delta.getY();
                    break;
                case EAST:
                    amount = size - delta.getX();
                    break;
                case SOUTH:
                    amount = mover.size() + delta.getY();
                    break;
                case WEST:
                    amount = mover.size() + delta.getX();
                    break;
                default:
                    return null;
            }
            for (int j = 0; j < amount; j++) {
                for (int s = 0; s < mover.size(); s++) {
                    switch (direction) {
                        case NORTH:
                            if (!direction.canMove(mover.getLocation().transform(s, j + mover.size(), 0))) {
                                direction = Direction.get((direction.toInteger() + 1) & 3);
                                continue main;
                            }
                            break;
                        case EAST:
                            if (!direction.canMove(mover.getLocation().transform(j + mover.size(), s, 0))) {
                                direction = Direction.get((direction.toInteger() + 1) & 3);
                                continue main;
                            }
                            break;
                        case SOUTH:
                            if (!direction.canMove(mover.getLocation().transform(s, -(j + 1), 0))) {
                                direction = Direction.get((direction.toInteger() + 1) & 3);
                                continue main;
                            }
                            break;
                        case WEST:
                            if (!direction.canMove(mover.getLocation().transform(-(j + 1), s, 0))) {
                                direction = Direction.get((direction.toInteger() + 1) & 3);
                                continue main;
                            }
                            break;
                        default:
                            return null;
                    }
                }
            }
            Location location = mover.getLocation().transform(direction, amount);
            return location;
        }
        return null;
    }

    /**
     * Checks if the mover is standing on an invalid position.
     *
     * @param l The location.
     * @return {@code True} if so.
     */
    private boolean isInsideEntity(Location l) {
        if (!(destination instanceof Entity)) {
            return false;
        }
        if (((Entity) destination).getWalkingQueue().isMoving()) {
            return false;
        }
        Location loc = destination.getLocation();
        int size = destination.size();
        return Pathfinder.isStandingIn(l.getX(), l.getY(), mover.size(), mover.size(), loc.getX(), loc.getY(), size, size);
    }

    /**
     * Gets the forceRun.
     *
     * @return The forceRun.
     */
    public boolean isForceRun() {
        return forceRun;
    }

    /**
     * Sets the forceRun.
     *
     * @param forceRun The forceRun to set.
     */
    public void setForceRun(boolean forceRun) {
        this.forceRun = forceRun;
    }

    /**
     * Sets the current destination.
     *
     * @param destination The destination.
     */
    public void setDestination(Node destination) {
        this.destination = destination;
        queuedValidation = null;
        previousLoc = null;
        interactLocation = null;
        usingTruncatedPath = false;
        resetRetry();
    }

    /**
     * Sets the last location.
     *
     * @param last The last location.
     */
    public void setLast(Location last) {
        this.last = last;
    }

}
