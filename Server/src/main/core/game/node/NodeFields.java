package core.game.node;

import core.api.utils.Vector;
import core.game.interaction.DestinationFlag;
import core.game.interaction.InteractPlugin;
import core.game.world.map.Direction;
import core.game.world.map.Location;

/**
 * Protected storage shared with Java subclasses of Node.
 */
public abstract class NodeFields {
    protected String name;
    protected Location location;
    protected int index;
    protected Direction direction;
    protected int size = 1;
    protected boolean active = true;
    protected InteractPlugin interactPlugin;
    protected DestinationFlag destinationFlag;
    protected boolean renderable = true;

    public String getName() {
        return name;
    }

    public Location getLocation() {
        return location;
    }

    public Direction getDirection() {
        return direction;
    }

    public InteractPlugin getInteraction() {
        if (interactPlugin != null && !interactPlugin.isInitialized()) {
            interactPlugin.setDefault();
        }
        return interactPlugin;
    }

    public DestinationFlag getDestinationFlag() {
        return destinationFlag;
    }

    public interface Accessors {
        int getId();
        int getIdHash();
        Location getCenterLocation();
        Vector getMathematicalCenter();
        String getName();
        String getUsername();
        int getIndex();
        void setIndex(int index);
        Location getLocation();
        void setLocation(Location location);
        Direction getDirection();
        void setDirection(Direction direction);
        int getSize();
        void setSize(int size);
        boolean isActive();
        void setActive(boolean active);
        InteractPlugin getInteraction();
        void setInteraction(InteractPlugin interactPlugin);
        DestinationFlag getDestinationFlag();
        void setDestinationFlag(DestinationFlag destinationFlag);
        boolean isRenderable();
        void setRenderable(boolean renderable);
    }
}
