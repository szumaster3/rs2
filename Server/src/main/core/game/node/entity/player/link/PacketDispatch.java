package core.game.node.entity.player.link;

import core.game.node.entity.player.Player;
import core.game.node.scenery.Scenery;
import core.game.system.task.Pulse;
import core.game.world.GameWorld;
import core.game.world.map.Location;
import core.game.world.map.RegionManager;
import core.game.world.update.flag.EntityFlag;
import core.game.world.update.flag.chunk.AnimateObjectUpdateFlag;
import core.game.world.update.flag.context.Animation;
import core.game.world.update.flag.context.Graphics;
import core.net.packet.PacketRepository;
import core.net.packet.out.Encoders578;
import core.net.packet.out.PacketContext.AccessMaskContext;
import core.net.packet.out.PacketContext.AnimateInterfaceContext;
import core.net.packet.out.PacketContext.AnimateObjectContext;
import core.net.packet.out.PacketContext.ChildPositionContext;
import core.net.packet.out.PacketContext.ConfigContext;
import core.net.packet.out.PacketContext.DisplayModelContext;
import core.net.packet.out.PacketContext.DisplayModelContext.ModelType;
import core.net.packet.out.PacketContext.GameMessageContext;
import core.net.packet.out.PacketContext.InterfaceConfigContext;
import core.net.packet.out.PacketContext.InterfaceSetAngleContext;
import core.net.packet.out.PacketContext.InterfaceSetModelRotationContext;
import core.net.packet.out.PacketContext.MusicContext;
import core.net.packet.out.PacketContext.PlayerContext;
import core.net.packet.out.PacketContext.LastLoginInfoContext;
import core.net.packet.out.PacketContext.PositionedGraphicContext;
import core.net.packet.out.PacketContext.RunScriptContext;
import core.net.packet.out.PacketContext.StringContext;
import core.net.packet.out.PacketContext.SystemUpdateContext;
import core.net.packet.out.PacketContext.VarcUpdateContext;
import core.net.packet.out.PacketContext.WindowsPaneContext;
import core.tools.Log;

import static core.api.ContentAPIKt.log;
import static core.api.ContentAPIKt.setVarp;

/**
 * Dispatches gameplay packets and registers entity updates for a player.
 *
 * @author Emperor
 * @author Vexia
 */
public final class PacketDispatch {

    /**
     * The player associated with this dispatcher.
     */
    private final Player player;

    /**
     * The reusable context for player-only packets.
     */
    private final PlayerContext context;

    /**
     * Creates a packet dispatcher for a player.
     *
     * @param player the packet recipient
     */
    public PacketDispatch(Player player) {
        this.player = player;
        this.context = new PlayerContext(player);
    }

    /**
     * Synchronizes the client's carried weight with the player's current weight.
     */
    public void sendRunWeight() {
        PacketRepository.send(Encoders578.UPDATE_RUNWEIGHT, getContext());
    }

    /**
     * Sends a spot animation targeting an indexed player or NPC.
     *
     * @param npc whether the target is an NPC
     * @param index the target entity index
     * @param id the spot animation id
     * @param delay the start delay
     * @param height the vertical offset
     * @throws IllegalArgumentException if the index exceeds the target type's range
     */
    public void sendEntitySpotAnimation(boolean npc, int index, int id, int delay, int height) {
        if (index < 0 || index >= (npc ? 32768 : 2048)) {
            throw new IllegalArgumentException("Invalid spot animation entity index");
        }
        sendGlobalSpotAnimation((npc ? 0x20000000 : 0x10000000) | index, id, delay, height);
    }

    /**
     * Sends an immediate spot animation at an absolute world tile.
     *
     * @param location the target tile
     * @param id the spot animation id
     * @param height the vertical offset
     * @throws IllegalArgumentException if the tile is outside the protocol coordinate range
     */
    public void sendTileSpotAnimation(Location location, int id, int height) {
        if (location.getX() < 0 || location.getX() > 16383 || location.getY() < 0
                || location.getY() > 16383 || location.getZ() < 0 || location.getZ() > 3) {
            throw new IllegalArgumentException("Invalid spot animation tile");
        }
        sendGlobalSpotAnimation(0x40000000 | (location.getZ() << 28)
                | (location.getX() << 14) | location.getY(), id, 0, height);
    }

    /**
     * Dispatches a global spot animation to an encoded target.
     *
     * @param target the packed entity or tile reference
     * @param id the spot animation id
     * @param delay the start delay
     * @param height the vertical offset
     */
    private void sendGlobalSpotAnimation(int target, int id, int delay, int height) {
        PacketRepository.send(Encoders578.GLOBAL_SPOT_ANIMATION,
                new core.net.packet.out.PacketContext.GlobalSpotAnimationContext(player, target, id, delay, height));
    }

    /**
     * Resets entity animations on the receiving client.
     */
    public void resetClientEntityAnimations() {
        PacketRepository.send(Encoders578.RESET_ENTITY_ANIMATIONS, getContext());
    }

    /**
     * Resets the receiving client's varp state.
     */
    public void resetClientVarps() {
        PacketRepository.send(Encoders578.RESET_CLIENT_VARPS, getContext());
    }

    /**
     * Invokes the client's dialog-abort hooks.
     */
    public void runDialogAbortHooks() {
        PacketRepository.send(Encoders578.RUN_DIALOG_ABORT_HOOKS, getContext());
    }

    /**
     * Sets the colour of an interface component.
     *
     * @param interfaceId the interface group id
     * @param childId the component id
     * @param rgb555 the packed 15-bit RGB colour
     */
    public void sendComponentColour(int interfaceId, int childId, int rgb555) {
        PacketRepository.send(Encoders578.IF_SETCOLOUR,
                new core.net.packet.out.PacketContext.ComponentValueContext(player, interfaceId, childId, rgb555));
    }

    /**
     * Sets the sprite of an interface component.
     *
     * @param interfaceId the interface group id
     * @param childId the component id
     * @param spriteId the sprite id
     */
    public void sendComponentSprite(int interfaceId, int childId, int spriteId) {
        PacketRepository.send(Encoders578.IF_SETSPRITE,
                new core.net.packet.out.PacketContext.ComponentValueContext(player, interfaceId, childId, spriteId));
    }

    /**
     * Sets a component model to the local player's body appearance.
     *
     * @param interfaceId the interface group id
     * @param childId the component id
     */
    public void sendSelfBodyModel(int interfaceId, int childId) {
        PacketRepository.send(Encoders578.IF_SET_SELF_BODY_MODEL,
                new core.net.packet.out.PacketContext.ComponentValueContext(player, interfaceId, childId, 0));
    }

    /**
     * Sets a component model to another player's body appearance.
     *
     * @param interfaceId the interface group id
     * @param childId the component id
     * @param playerIndex the target player index
     * @param nameHash the target player's name hash
     */
    public void sendPlayerBodyModel(int interfaceId, int childId, int playerIndex, int nameHash) {
        PacketRepository.send(Encoders578.IF_SET_PLAYER_BODY_MODEL,
                new core.net.packet.out.PacketContext.InterfacePlayerModelContext(player, interfaceId, childId, playerIndex, nameHash));
    }

    /**
     * Sets a component model using three identity kit values.
     *
     * @param interfaceId the interface group id
     * @param childId the component id
     * @param kit1 the first kit id
     * @param kit2 the second kit id
     * @param kit3 the third kit id
     */
    public void sendIdentityKitModel(int interfaceId, int childId, int kit1, int kit2, int kit3) {
        PacketRepository.send(Encoders578.IF_SET_IDENTITY_KIT_MODEL,
                new core.net.packet.out.PacketContext.InterfaceKitModelContext(player, interfaceId, childId, kit1, kit2, kit3));
    }

    /**
     * Sends an animation directly to an indexed NPC on this client.
     *
     * @param npcIndex the NPC index
     * @param sequenceId the animation sequence id
     * @param delay the start delay
     */
    public void sendDirectNpcAnimation(int npcIndex, int sequenceId, int delay) {
        PacketRepository.send(Encoders578.NPC_ANIMATION_DIRECT,
                new core.net.packet.out.PacketContext.DirectNpcAnimationContext(player, npcIndex, sequenceId, delay));
    }

    /**
     * Sends an incremental clan member update.
     *
     * @param name the member name
     * @param alternateName the alternate name
     * @param world the world id
     * @param rank the clan rank
     * @param worldName the world display name
     */
    public void sendClanMemberUpdate(String name, String alternateName, int world, int rank, String worldName) {
        PacketRepository.send(Encoders578.CLAN_MEMBER_INCREMENTAL,
                new core.net.packet.out.PacketContext.ClanMemberUpdateContext(player, name, alternateName, world, rank, worldName));
    }

    /**
     * Updates unsigned 24-bit values for consecutive interface components. Null arrays and counts outside 1–82 are ignored.
     *
     * @param interfaceId the interface group id
     * @param firstChild the first component id
     * @param values the values in component order
     */
    public void sendComponent24BitValues(int interfaceId, int firstChild, int[] values) {
        if (values == null || values.length < 1 || values.length > 82) return;
        PacketRepository.send(Encoders578.IF_COMPONENT_24BIT_VALUES,
                new core.net.packet.out.PacketContext.Component24BitValuesContext(player, interfaceId, firstChild, values.clone()));
    }

    /**
     * Sets the client's entity rendering priority mode.
     *
     * @param mode the rendering mode (0 or 1)
     */
    public void sendEntityRenderPriority(int mode) {
        PacketRepository.send(Encoders578.ENTITY_RENDER_PRIORITY,
                new core.net.packet.out.PacketContext.EntityRenderPriorityContext(player, mode));
    }

    /**
     * Sends a 24-byte client random-data seed. Other lengths and null data are ignored.
     *
     * @param data the 24-byte seed
     */
    public void sendClientRandomData(byte[] data) {
        if (data == null || data.length != 24) return;
        PacketRepository.send(Encoders578.CLIENT_RANDOM_DATA,
                new core.net.packet.out.PacketContext.ClientRandomDataContext(player, data));
    }

    /**
     * Sends a client settings cookie value. Null values are ignored.
     *
     * @param settings the settings token
     */
    public void sendClientSettingsCookie(String settings) {
        if (settings == null) return;
        PacketRepository.send(Encoders578.CLIENT_SETTINGS_COOKIE,
                new core.net.packet.out.PacketContext.ClientSettingsCookieContext(player, settings));
    }

    /**
     * Requests that the client open a URL. Null values are ignored.
     *
     * @param url the target URL
     */
    public void sendOpenUrl(String url) {
        if (url == null) return;
        PacketRepository.send(Encoders578.OPEN_URL,
                new core.net.packet.out.PacketContext.OpenUrlContext(player, url));
    }

    /**
     * Sets the font of an interface component.
     *
     * @param interfaceId the interface group id
     * @param childId the component id
     * @param fontId the font id
     */
    public void sendComponentFont(int interfaceId, int childId, int fontId) {
        PacketRepository.send(Encoders578.IF_SET_FONT,
                new core.net.packet.out.PacketContext.ComponentValueContext(player, interfaceId, childId, fontId));
    }

    /**
     * Sets the vertical scroll position of an interface component.
     *
     * @param interfaceId the interface group id
     * @param childId the component id
     * @param scrollY the vertical scroll offset
     */
    public void sendComponentScrollY(int interfaceId, int childId, int scrollY) {
        PacketRepository.send(Encoders578.IF_SET_SCROLL_Y,
                new core.net.packet.out.PacketContext.ComponentValueContext(player, interfaceId, childId, scrollY));
    }

    /**
     * Removes a client-side item container.
     *
     * @param containerId the container id
     * @param split whether to use the alternate container namespace
     */
    public void deleteClientContainer(int containerId, boolean split) {
        PacketRepository.send(Encoders578.DELETE_CLIENT_CONTAINER,
                new core.net.packet.out.PacketContext.DeleteClientContainerContext(player, containerId, split));
    }

    /**
     * Sends a player variable update without modifying server-side state.
     *
     * @param index the varp id
     * @param value the variable value
     */
    public void sendVarp(int index, int value) {
        PacketRepository.send(Encoders578.CONFIG, new ConfigContext(player, index, value));
    }

    /**
     * Sends an integer client variable update using a short index.
     *
     * @param index the varc id
     * @param value the variable value
     */
    public void sendVarcUpdate(short index, int value) {
        sendVarcUpdate((int) index, value);
    }

    /**
     * Sends an integer client variable update.
     *
     * @param index the varc id
     * @param value the variable value
     */
    public void sendVarcUpdate(int index, int value) {
        PacketRepository.send(Encoders578.VARC_UPDATE, new VarcUpdateContext(player, index, value));
    }

    /**
     * Sends a string client variable update.
     *
     * @param index the string varc id
     * @param value the variable value
     */
    public void sendVarcString(int index, String value) {
        PacketRepository.send(Encoders578.VARC_STRING_UPDATE,
                new core.net.packet.out.PacketContext.VarcStringUpdateContext(player, index, value));
    }

    /**
     * Sends a game message subject to the player's chat filter and a 255-character limit.
     *
     * @param message the message text; null is ignored
     */
    public void sendMessage(String message) {
        if (message == null) {
            return;
        }
        if (player.getAttribute("chat_filter") != null && !message.contains("<col=CC6600>") && !message.contains("<col=FFFF00>")) {
            return;
        }
        if (message.length() > 255) {
            log(this.getClass(), Log.ERR, "Message length out of bounds (" + message + ")!");
            message = message.substring(0, 255);
        }
        PacketRepository.send(Encoders578.MESSAGE_GAME, new GameMessageContext(player, message));
    }

    /**
     * Sends game messages in the supplied order.
     *
     * @param messages the message texts
     */
    public void sendMessages(final String... messages) {
        for (String message : messages) {
            sendMessage(message);
        }
    }

    /**
     * Schedules a one-shot delivery of game messages.
     *
     * @param ticks the delay in game ticks
     * @param messages the message texts
     */
    public void sendMessages(int ticks, final String... messages) {
        GameWorld.getPulser().submit(new Pulse(ticks, player) {
            @Override
            public boolean pulse() {
                for (String message : messages) {
                    sendMessage(message);
                }
                return true;
            }
        });
    }

    /**
     * Schedules a one-shot delivery of a game message.
     *
     * @param message the message text
     * @param ticks the delay in game ticks
     */
    public void sendMessage(final String message, int ticks) {
        GameWorld.getPulser().submit(new Pulse(ticks, player) {
            @Override
            public boolean pulse() {
                sendMessage(message);
                return true;
            }
        });
    }


    /**
     * Sets the event mask for an inclusive range of component slots.
     *
     * @param settingsHash the event mask
     * @param childId the component id
     * @param interfaceId the interface group id
     * @param offset the first slot index
     * @param length the last slot index (inclusive)
     */
    public void sendIfaceSettings(int settingsHash, int childId, int interfaceId, int offset, int length) {
        PacketRepository.send(Encoders578.SET_INTERFACE_SETTINGS, new AccessMaskContext(player, settingsHash, childId, interfaceId, offset, length));
    }

    /**
     * Opens a top-level client interface.
     *
     * @param windowId the interface group id
     * @param type the opening mode
     */
    public void sendWindowsPane(int windowId, int type) {
        PacketRepository.send(Encoders578.IF_OPENTOP, new WindowsPaneContext(player, windowId, type));
    }

    /**
     * Synchronizes the client's system update countdown.
     *
     * @param time the remaining time in game ticks
     */
    public void sendSystemUpdate(int time) {
        PacketRepository.send(Encoders578.UPDATE_REBOOT_TIMER, new SystemUpdateContext(player, time));
    }

    /**
     * Requests playback of a music track.
     *
     * @param musicId the music track id
     */
    public void sendMusic(int musicId) {
        PacketRepository.send(Encoders578.MUSIC_PACKET, new MusicContext(player, musicId));
    }

    /**
     * Requests temporary music playback.
     *
     * @param musicId the temporary music id
     */
    public void sendTempMusic(int musicId) {
        PacketRepository.send(Encoders578.MUSIC_PACKET, new MusicContext(player, musicId, true));
    }

    /**
     * Updates an integer varc through the legacy script-config API.
     *
     * @param id the varc id
     * @param value the variable value
     * @param types the legacy argument descriptor, which must be empty
     * @param parameters the legacy arguments, which must be empty
     * @deprecated Use {@link #sendVarcUpdate(int, int)} instead.
     */
    @Deprecated
    public void sendScriptConfig(int id, int value, String types, Object... parameters) {
        // VARC_SMALL / VARC_LARGE only carry a numeric variable, not CS2 arguments.
        if (types == null || !types.isEmpty() || parameters == null || parameters.length != 0) {
            log(getClass(), Log.WARN, "Rejected legacy script config arguments for varc " + id);
            return;
        }
        sendVarcUpdate(id, value);
    }

    /**
     * Requests execution of a client script with an explicit argument descriptor.
     *
     * @param id the client script id
     * @param string the argument type descriptor
     * @param objects the script arguments in packet serialization order
     */
    public void sendRunScript(int id, String string, Object... objects) {
        PacketRepository.send(Encoders578.RUNCLIENTSCRIPT, new RunScriptContext(player, id, string, objects));
    }

    /**
     * Updates the text of an interface component.
     *
     * @param string the new text
     * @param interfaceId the interface group id
     * @param lineId the component id
     */
    public void sendString(String string, int interfaceId, int lineId) {
        PacketRepository.send(Encoders578.IF_SETTEXT, new StringContext(player, string, interfaceId, lineId));
    }

    /**
     * Synchronizes the client's run energy with the player's current energy.
     */
    public void sendRunEnergy() {
        PacketRepository.send(Encoders578.UPDATE_RUNENERGY, getContext());
    }

    /**
     * Sends the client logout packet.
     */
    public void sendLogout() {
        PacketRepository.send(Encoders578.LOGOUT, getContext());
    }

    /**
     * Sets the animation sequence of an interface component.
     *
     * @param animationId the animation sequence id
     * @param interfaceId the interface group id
     * @param childId the component id
     */
    public void sendAnimationInterface(int animationId, int interfaceId, int childId) {
        PacketRepository.send(Encoders578.IF_SETANIM, new AnimateInterfaceContext(player, animationId, interfaceId, childId));
    }

    /**
     * Displays the local player model in an interface component.
     *
     * @param interfaceId the interface group id
     * @param childId the component id
     */
    public void sendPlayerOnInterface(int interfaceId, int childId) {
        // fixme right now for iface 68-71 the player is massive
        // The zoom for the other windows is 2150
        // These four interfaces need a zoom of 796. The player model packet has no zoom field.
        PacketRepository.send(Encoders578.DISPLAY_MODEL, new DisplayModelContext(player, interfaceId, childId));
    }

    /**
     * Displays an NPC definition model in an interface component.
     *
     * @param npcId the NPC definition id
     * @param interfaceId the interface group id
     * @param childId the component id
     */
    public void sendNpcOnInterface(int npcId, int interfaceId, int childId) {
        PacketRepository.send(Encoders578.DISPLAY_MODEL, new DisplayModelContext(player, npcId, interfaceId, childId));
    }

    /**
     * Displays a raw model in an interface component.
     *
     * @param modelID the model id
     * @param interfaceId the interface group id
     * @param childId the component id
     * @param zoom the requested zoom, retained in the context but not encoded by IF_SETMODEL
     */
    public void sendModelOnInterface(int modelID, int interfaceId, int childId, int zoom) {
        PacketRepository.send(Encoders578.DISPLAY_MODEL, new DisplayModelContext(player, ModelType.MODEL, modelID, 0, interfaceId, childId, zoom));
    }

    /**
     * Sets an interface component's position.
     *
     * @param interfaceId the interface group id
     * @param childId the component id
     * @param positionX the horizontal offset
     * @param positionY the vertical offset
     */
    public void sendRepositionOnInterface(int interfaceId, int childId, int positionX, int positionY) {
        PacketRepository.send(Encoders578.IF_SETPOSITION, new ChildPositionContext(player, interfaceId, childId, positionX, positionY));
    }

    /**
     * Sets an interface component's model zoom and orientation.
     *
     * @param interfaceId the interface group id
     * @param childId the component id
     * @param zoom the model zoom
     * @param pitch the pitch angle
     * @param yaw the yaw angle
     */
    public void sendAngleOnInterface(int interfaceId, int childId, int zoom, int pitch, int yaw) {
        PacketRepository.send(Encoders578.IF_SETANGLE, new InterfaceSetAngleContext(player, pitch, zoom, yaw, interfaceId, childId));
    }

    /**
     * Displays an item model in an interface component.
     *
     * @param itemId the item definition id
     * @param amount the item quantity
     * @param interfaceId the interface group id
     * @param childId the component id
     */
    public void sendItemOnInterface(int itemId, int amount, int interfaceId, int childId) {
        PacketRepository.send(Encoders578.DISPLAY_MODEL, new DisplayModelContext(player, ModelType.ITEM, itemId, amount, interfaceId, childId));
    }

    /**
     * Displays an item model using the supplied display value.
     *
     * @param itemId the item definition id
     * @param zoom the value passed through the model context's zoom field
     * @param interfaceId the interface group id
     * @param childId the component id
     */
    public void sendItemZoomOnInterface(int itemId, int zoom, int interfaceId, int childId) {
        PacketRepository.send(Encoders578.DISPLAY_MODEL, new DisplayModelContext(player, ModelType.ITEM, itemId, 0, interfaceId, childId, zoom));
    }

    /**
     * Configures interface item options using client script 150.
     *
     * @param interfaceId the interface group id
     * @param componentId the component id
     * @param key the item container key
     * @param width the grid width
     * @param height the grid height
     * @param options the item option labels
     */
    public void sendInterSetItemsOptionsScript(int interfaceId, int componentId, int key, int width, int height, String... options) {
        sendInterSetItemsOptionsScript(interfaceId, componentId, key, false, width, height, options);
    }

    /**
     * Configures interface item options using client script 150 or 695.
     *
     * @param interfaceId the interface group id
     * @param componentId the component id
     * @param key the item container key
     * @param negativeKey whether to select script 695
     * @param width the grid width
     * @param height the grid height
     * @param options the item option labels
     */
    public void sendInterSetItemsOptionsScript(int interfaceId, int componentId, int key, boolean negativeKey, int width, int height, String... options) {
        Object[] parameters = new Object[6 + options.length];
        int index = 0;
        for (int count = options.length - 1; count >= 0; count--)
            parameters[index++] = options[count];
        parameters[index++] = -1; // dunno but always this
        parameters[index++] = 0;// dunno but always this, maybe startslot?
        parameters[index++] = height;
        parameters[index++] = width;
        parameters[index++] = key;
        parameters[index++] = interfaceId << 16 | componentId;
        sendRunScript(negativeKey ? 695 : 150, parameters);
        // name says*/
    }

    /**
     * Requests execution of a client script with an inferred argument descriptor.
     *
     * @param scriptId the client script id
     * @param params the script arguments in packet serialization order
     */
    public void sendRunScript(int scriptId, Object... params) {
        String parameterTypes = "";
        if (params != null) {
            for (int count = params.length - 1; count >= 0; count--) {
                if (params[count] instanceof String)
                    parameterTypes += "s"; // string
                else
                    parameterTypes += "i"; // integer
            }
        }
        sendRunScript(scriptId, parameterTypes, params);
    }


    /**
     * Displays an item model through the legacy quantity and zoom overload.
     *
     * @param itemId the item definition id
     * @param amount the value forwarded as the model context's zoom
     * @param zoom the requested zoom, currently unused
     * @param interfaceId the interface group id
     * @param childId the component id
     */
    public void sendItemZoomOnInterface(int itemId, int amount, int zoom, int interfaceId, int childId) {
        PacketRepository.send(Encoders578.DISPLAY_MODEL, new DisplayModelContext(player, ModelType.ITEM, itemId, 0, interfaceId, childId, amount));
    }

    /**
     * Sets the visibility of an interface component.
     *
     * @param interfaceId the interface group id
     * @param childId the component id
     * @param hide whether to hide the component
     */
    public void sendInterfaceConfig(int interfaceId, int childId, boolean hide) {
        PacketRepository.send(Encoders578.IF_SETHIDE, new InterfaceConfigContext(player, interfaceId, childId, hide));
    }

    /**
     * Registers an animation in the player's entity update masks.
     *
     * @param id the animation sequence id
     */
    public void sendAnimation(int id) {
        player.getUpdateMasks().register(EntityFlag.Animate, new Animation(id));
    }

    /**
     * Registers a delayed animation in the player's entity update masks.
     *
     * @param id the animation sequence id
     * @param delay the start delay
     */
    public void sendAnimation(int id, int delay) {
        player.getUpdateMasks().register(EntityFlag.Animate, new Animation(id, delay));
    }

    /**
     * Registers a spot animation in the player's entity update masks.
     *
     * @param id the spot animation id
     */
    public void sendGraphic(int id) {
        player.getUpdateMasks().register(EntityFlag.SpotAnim, new Graphics(id));
    }

    /**
     * Sends a positioned graphic to this player.
     *
     * @param id the spot animation id
     * @param height the vertical offset
     * @param delay the start delay
     * @param location the target tile
     */
    public void sendPositionedGraphic(int id, int height, int delay, Location location) {
        PacketRepository.send(Encoders578.POSITIONED_GRAPHIC, new PositionedGraphicContext(player, new Graphics(id, height, delay), location, 0, 0));
    }

    /**
     * Sends an immediate positioned graphic to players local to a tile.
     *
     * @param id the spot animation id
     * @param location the target tile
     */
    public void sendGlobalPositionGraphic(int id, Location location) {
        for (Player player : RegionManager.getLocalPlayers(location)) {
            player.getPacketDispatch().sendPositionedGraphic(id, 0, 0, location);
        }
    }

    /**
     * Sends a positioned graphic using an existing graphics context.
     *
     * @param graphics the graphic parameters
     * @param location the target tile
     */
    public void sendPositionedGraphics(Graphics graphics, Location location) {
        PacketRepository.send(Encoders578.POSITIONED_GRAPHIC, new PositionedGraphicContext(player, graphics, location, 0, 0));
    }

    /**
     * Sets the per-tick model rotation increments of an interface component.
     *
     * @param id the interface group id
     * @param componentId the component id
     * @param pitch the signed pitch increment per client tick
     * @param yaw the signed yaw increment per client tick
     */
    public void sendInterfaceAnimateRotation(int id, int componentId, int pitch, int yaw) {
        PacketRepository.send(Encoders578.INTERFACE_SET_MODEL_ROTATION, new InterfaceSetModelRotationContext(player, id, componentId, pitch, yaw));
    }

    /**
     * Registers a scenery animation in the region chunk's update flags.
     *
     * @param object the target scenery
     * @param animation the animation to register
     */
    public void sendSceneryAnimation(Scenery object, Animation animation) {
        animation = new Animation(animation.getId(), animation.getDelay(), animation.getPriority());
        animation.setObject(object);
        RegionManager.getRegionChunk(object.getLocation()).flag(new AnimateObjectUpdateFlag(animation));
    }

    /**
     * Dispatches a scenery animation locally or through the region chunk.
     *
     * @param object the target scenery
     * @param animation the animation parameters
     * @param global whether to register a chunk-wide update instead of a direct packet
     */
    public void sendSceneryAnimation(Scenery object, Animation animation, boolean global) {
        if (global) {
            sendSceneryAnimation(object, animation);
            return;
        }
        animation.setObject(object);
        PacketRepository.send(Encoders578.ANIMATE_OBJECT_PACKET, new AnimateObjectContext(player, animation));
    }

    /**
     * Registers a spot animation with a vertical offset in the player's update masks.
     *
     * @param id the spot animation id
     * @param height the vertical offset
     */
    public void sendGraphic(int id, int height) {
        player.getUpdateMasks().register(EntityFlag.SpotAnim, new Graphics(id, height));
    }

    /**
     * Sends a varp update through the legacy configuration API.
     *
     * @param id the varp id
     * @param value the variable value
     * @param cs2 the legacy CS2 flag carried in the context
     */
    public void sendVarClient(int id, int value, boolean cs2) {
        PacketRepository.send(Encoders578.CONFIG, new ConfigContext(player, id, value, cs2));
    }

    /**
     * Sets the entire varp to the supplied value shifted left; existing bits are not preserved.
     *
     * @param varpIndex the backing varp id
     * @param offset the left shift distance
     * @param value the value to shift
     */
    public void sendLeftShiftedVarbit(int varpIndex, int offset, int value) {
        setVarp(player, varpIndex, (value << offset));
    }

    /**
     * Sets the entire varp to the supplied value shifted right; existing bits are not preserved.
     *
     * @param varpIndex the backing varp id
     * @param offset the arithmetic right shift distance
     * @param value the value to shift
     */
    public void sendRightShiftedVarbit(int varpIndex, int offset, int value) {
        setVarp(player, varpIndex, (value >> offset));
    }


    /**
     * Returns the player associated with this dispatcher.
     *
     * @return the packet recipient
     */
    public Player getPlayer() {
        return player;
    }

    /**
     * Returns the reusable player packet context.
     *
     * @return the player context
     */
    public PlayerContext getContext() {
        return context;
    }

    /**
     * Updates an integer varc through the legacy script-config alias.
     *
     * @param id the varc id
     * @param value the variable value
     * @param type the legacy argument descriptor, which must be empty
     * @param params the legacy arguments, which must be empty
     * @deprecated Use {@link #sendVarcUpdate(int, int)} instead.
     */
    @Deprecated
    public void sendScriptConfigs(int id, int value, String type, Object... params) {
        sendScriptConfig(id, value, type, params);
    }

    /**
     * Restarts animations of an active interface by reopening it through the interface manager.
     *
     * @param id the interface group id
     */
    public void resetInterface(int id) {
        if (!player.getInterfaceManager().resetInterfaceAnimations(id)) {
            log(getClass(), Log.WARN, "Cannot reopen interface " + id + " to reset its animations");
        }
    }

    /**
     * Sends the account's last recorded login IP address.
     */
    public void sendLastLoginInfo() {
        PacketRepository.send(Encoders578.LAST_LOGIN_INFO,
                new LastLoginInfoContext(player, player.getDetails().accountInfo.getLastUsedIp()));
    }

}