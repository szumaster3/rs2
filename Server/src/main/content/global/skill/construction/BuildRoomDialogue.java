package content.global.skill.construction;


import core.game.dialogue.Dialogue;
import core.game.dialogue.DialogueInterpreter;
import core.game.node.entity.player.Player;
import core.game.node.entity.skill.Skills;
import core.game.node.item.Item;
import core.game.node.scenery.Scenery;
import core.game.node.scenery.SceneryBuilder;
import core.game.world.map.Direction;
import core.game.world.map.Location;
import core.game.world.map.RegionChunk;
import core.plugin.Initializable;
import shared.consts.Items;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles the building a room dialogue.
 *
 * @author Emperor
 */
@Initializable
public final class BuildRoomDialogue extends Dialogue {

    /**
     * The door hotspot.
     */
    private Scenery door;

    /**
     * The direction.
     */
    private Direction[] directions;

    /**
     * The room exits.
     */
    private boolean[] exits;

    /**
     * The rotation index.
     */
    private int index;

    /**
     * The boundaries of the room to build.
     */
    private List<Scenery> boundaries = new ArrayList<>(20);

    /**
     * The room we're building.
     */
    private Room room;
    private int[] movingFrom;
    private Room movingRoom;

    /**
     * The room x-coordinate.
     */
    private int roomX;

    /**
     * The room y-coordinate.
     */
    private int roomY;

    /**
     * The room z-coordinate (3 for dungeon).
     */
    private int roomZ;

    /**
     * Instantiates a new Build room dialogue.
     */
    public BuildRoomDialogue() {
        super();
    }

    /**
     * Instantiates a new Build room dialogue.
     *
     * @param player the player
     */
    public BuildRoomDialogue(Player player) {
        super(player);
    }

    @Override
    public Dialogue newInstance(Player player) {
        return new BuildRoomDialogue(player);
    }

    @Override
    public boolean open(Object... args) {
        player.getInterfaceManager().close();
        RoomProperties props = (RoomProperties) args[0];
        if (player.getSkills().getStaticLevel(Skills.CONSTRUCTION) < props.getLevel()) {
            interpreter.sendPlainMessage(false, "You need a Construction level of " + props.getLevel() + " to buy this room.");
            stage = 2;
            return true;
        }
        if (!player.getInventory().contains(995, props.getCost())) {
            interpreter.sendPlainMessage(false, "You need " + props.getCost() + " coins to buy this room.");
            stage = 2;
            return true;
        }
        this.door = (Scenery) player.getAttribute("con:hsobject");
        if (door == null || !door.isActive() || !player.getHouseManager().isBuildingMode()
                || !player.getHouseManager().isInHouse(player)) return false;
        int[] pos = BuildingUtils.getRoomPosition(player, door);
        roomX = pos[0];
        roomY = pos[1];
        if (!inBounds()) {
            interpreter.sendPlainMessage(false, "Your house is too large. TODO: correct message");
            stage = 2;
            return true;
        }
        roomZ = player.getLocation().getZ();
        if (roomZ != 0) {
            Room r = player.getHouseManager().getRooms()[roomZ - 1][roomX][roomY];
            if (r == null || r.getProperties().isLand()) {
                interpreter.sendPlainMessage(false, "You can't build a room here, you need a room to build on.");
                stage = 2;
                return true;
            }
        }
        if (HouseManager.isInDungeon(player)) {
            if (props.isLand()) {
                interpreter.sendPlainMessage(false, "You can't build this room inside your dungeon.");
                stage = 2;
                return true;
            }
            roomZ = 3;
        } else if (props.isDungeon()) {
            interpreter.sendPlainMessage(false, "You can only build this room in your dungeon.");
            stage = 2;
            return true;
        }
        if (props.isLand() && roomZ != 0) {
            interpreter.sendPlainMessage(false, props == RoomProperties.MENAGERIE ? "You can only build a menagerie on the ground floor." : "A garden can only be on ground floor.");
            stage = 2;
            return true;
        }
        movingFrom = props == RoomProperties.MENAGERIE ? Menagerie.findRoom(player.getHouseManager()) : null;
        movingRoom = movingFrom == null ? null : player.getHouseManager().getRooms()[0][movingFrom[0]][movingFrom[1]];
        if (player.getHouseManager().hasRoomAt(roomZ, roomX, roomY)
                || movingRoom == null && player.getHouseManager().getRoomAmount() >= player.getHouseManager().getMaximumRooms(player)) {
            interpreter.sendPlainMessage(false, "You cannot build another room here.");
            stage = 2;
            return true;
        }
        if (movingRoom != null && player.getHouseManager().hasRoomAt(1, movingFrom[0], movingFrom[1])) {
            interpreter.sendPlainMessage(false, "You cannot move a room supporting another room.");
            stage = 2;
            return true;
        }
        if (props == RoomProperties.MENAGERIE && !Menagerie.available(player.getHouseManager().getStyle())) {
            interpreter.sendPlainMessage(false, "The menagerie layout could not be loaded. Please report this issue.");
            stage = 2;
            return true;
        }
        this.room = Room.create(player, props);
        this.exits = room.getExits(Direction.NORTH);
        this.index = 0;
        this.directions = BuildingUtils.getAvailableRotations(player, exits, roomZ, roomX, roomY);
        while (directions[index] == null) {
            if (++index == directions.length) {
                interpreter.sendPlainMessage(false, "There's no space to build this room.");
                stage = 2;
                return true;
            }
        }
        options("Rotate clockwise", "Rotate anticlockwise", movingRoom != null ? "Move" : "Build", "Cancel");
        stage = 1;
        drawGhostRoom();
        return true;
    }

    /**
     * Checks if the room to be built is in the available boundaries of the house.
     *
     * @return The boundaries.
     */
    private boolean inBounds() {
        if (roomX < 0 || roomX >= 8 || roomY < 0 || roomY >= 8) {
            return false;
        }
        Rectangle bounds = player.getHouseManager().getBoundaries();
        int max = player.getHouseManager().getMaximumDimension(player);
        if ((roomX < bounds.x || roomX >= bounds.x + bounds.width) && bounds.width >= max) {
            return false;
        }
        if ((roomY < bounds.y || roomY >= bounds.y + bounds.height) && bounds.height >= max) {
            return false;
        }
        return true;
    }

    @Override
    public boolean close() {
        for (Scenery object : boundaries) {
            SceneryBuilder.remove(object);
        }
        boundaries.clear();
        return super.close();
    }

    @Override
    public boolean handle(int interfaceId, int buttonId) {
        switch (stage) {
            case 1:
                switch (buttonId) {
                    case 1:
                    case 2:
                        rotate(buttonId == 2);
                        options("Rotate clockwise", "Rotate anticlockwise", movingRoom != null ? "Move" : "Build", "Cancel");
                        return true;
                    case 3:
                        HouseManager house = player.getHouseManager();
                        if (!house.isInHouse(player) || !house.isBuildingMode() || !door.isActive()
                                || house.hasRoomAt(roomZ, roomX, roomY)
                                || (movingRoom == null && house.getRoomAmount() >= house.getMaximumRooms(player))
                                || (room.getProperties() == RoomProperties.MENAGERIE && movingRoom == null && Menagerie.findRoom(house) != null)
                                || (movingRoom != null && house.getRooms()[0][movingFrom[0]][movingFrom[1]] != movingRoom)) {
                            end();
                            return true;
                        }
                        if (player.getInventory().contains(Items.COINS_995, room.getProperties().getCost())
                                && player.getInventory().remove(new Item(Items.COINS_995, room.getProperties().getCost()))) {
                            boolean standingInOldRoom = movingRoom != null && player.getLocation().getChunkX() == movingFrom[0]
                                    && player.getLocation().getChunkY() == movingFrom[1];
                            if (movingRoom != null) {
                                for (int i = 0; i < room.getHotspots().length; i++) {
                                    room.getHotspots()[i].setDecorationIndex(movingRoom.getHotspots()[i].getDecorationIndex());
                                }
                                house.getRooms()[0][movingFrom[0]][movingFrom[1]] = null;
                            }
                            for (Scenery object : boundaries) SceneryBuilder.remove(object);
                            boundaries.clear();
                            room.setRotation(directions[index]);
                            BuildingUtils.buildRoom(player, room, roomZ, roomX, roomY, room.getExits(), true);
                            if (standingInOldRoom) player.getProperties().setTeleportLocation(house.getEnterLocation());
                            end();
                            return true;
                        }
                        interpreter.sendPlainMessage(false, "You need " + room.getProperties().getCost() + " coins to buy this room.");
                        stage = 2;
                        return true;
                    case 4:
                        end();
                        return true;
                }
                break;
            case 2:
                end();
                return true;
        }
        return false;
    }

    /**
     * Rotates the room.
     *
     * @param counter If we're rotating counterclockwise.
     */
    private void rotate(boolean counter) {
        Direction direction = null;
        while ((direction = directions[index = (index + (counter ? 3 : 1)) % 4]) == null) {

        }
        room.setRotation(direction);
        drawGhostRoom();
    }

    /**
     * Draws the current boundaries of the room to build.
     */
    private void drawGhostRoom() {
        for (Scenery object : boundaries) {
            SceneryBuilder.remove(object);
        }
        int rotation = directions[index].toInteger();
        boundaries.clear();
        // Chapel window hotspots include solid wall sections, unlike the other build previews.
        int chapelWindow = room.getProperties() == RoomProperties.CHAPEL ? BuildHotspot.CHAPEL_WINDOW.getObjectId(player.getHouseManager().getStyle()) : -1;
        Location base = player.getViewport().getRegion().getBaseLocation().transform(roomX << 3, roomY << 3, player.getLocation().getZ());
        for (int x = 0; x < 8; x++) {
            for (int y = 0; y < 8; y++) {
                Scenery[] objects = room.getChunk().getObjects(x, y);
                for (Scenery object : objects) {
                    if (object == null || object.getId() == chapelWindow) continue;
                    if (object.getDefinition().hasAction("build") || room.getProperties() == RoomProperties.MENAGERIE && Menagerie.isPassiveDoor(object.getId())) {
                        int[] pos = RegionChunk.getRotatedPosition(x, y, object.getDefinition().sizeX, object.getDefinition().sizeY, object.getRotation(), rotation);
                        Scenery obj = object.transform(room.getProperties() == RoomProperties.MENAGERIE ? Menagerie.buildingDoor(object.getId()) : object.getId(), (object.getRotation() + rotation) % 4, base.transform(pos[0], pos[1], 0));
                        boundaries.add(SceneryBuilder.add(obj));
                    }
                }
            }
        }
    }

    @Override
    public int[] getIds() {
        return new int[]{DialogueInterpreter.getDialogueKey("con:room")};
    }

}
