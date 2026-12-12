package core.game.node.entity.player.link;

import com.google.gson.JsonObject;
import content.minigame.trawler.plugin.FishingTrawlerSession;
import core.cache.def.impl.AnimationDefinition;
import core.game.node.entity.combat.DeathTask;
import core.game.node.entity.impl.Animator;
import core.game.node.entity.player.Player;
import core.game.node.entity.npc.NPC;
import core.game.node.item.Item;
import core.game.system.config.ItemConfigParser;
import core.game.world.GameWorld;
import core.game.world.update.flag.context.Animation;
import core.net.packet.IoBuffer;
import core.net.packet.PacketRepository;
import core.net.packet.out.Encoders578;
import core.net.packet.out.PacketContext.PlayerContext;
import core.net.packet.ServerProt;

import java.nio.ByteBuffer;
import java.util.concurrent.ThreadLocalRandom;

import static core.api.ContentAPIKt.*;
import shared.consts.Vars;

/**
 * Manages a player and interface settings.
 * @author Emperor
 */
public final class Settings {

    /**
     * Available sitting poses used when the player starts resting.
     */
    private static final RestDefinition[] REST_DATA = RestDefinition.values();

    /**
     * Rest data selected for the current or most recent session.
     */
    private RestDefinition restDefinition = RestDefinition.STRAIGHT;

    /**
     * Musician the player is listening to while resting, or {@code null}.
     */
    private NPC restMusician;

    /**
     * Player whose settings are managed by this instance.
     */
    private final Player player;

    /**
     * Player's remaining run energy.
     */
    private double runEnergy = 100.0;

    /**
     * Whether the player is currently resting.
     */
    private boolean resting;

    /**
     * Tick when the rest-start animation is expected to finish.
     */
    private int restBeginUntil = -1;

    /**
     * Tick when the stand-up animation is expected to finish.
     */
    private int restEndUntil = -1;

    /**
     * @return {@code true} if the player is currently resting
     */
    public boolean isResting() {
        return resting;
    }

    /**
     * @return {@code true} if the player is resting and listening to a musician
     */
    public boolean isListeningToMusician() {
        return resting && restMusician != null;
    }

    /**
     * @return the base animation set for the selected rest data
     */
    public int getRestingBas() {
        return restDefinition.bas;
    }

    /**
     * Starts resting without listening to a musician.
     * Does nothing if the player is already resting.
     */
    public void startRest() {
        if (resting) {
            player.getPacketDispatch().sendMessage("You are already resting.");
            return;
        }
        startRest(null, -1);
    }

    /**
     * Starts resting, optionally listening to a nearby musician.
     *
     * @param musician musician to listen to, or {@code null} to rest without music
     * @param track temporary music track to play; a negative value stops the
     *              temporary track
     */
    public void startRest(NPC musician, int track) {
        FishingTrawlerSession trawler = player.getAttribute("ft-session");
        if (trawler != null && trawler.getBoatSank()) return;
        if (isRestBlocked() || isStandingUpFromRest()) return;
        if (musician != null && !canListenTo(musician)) return;
        if (resting) {
            if (restMusician == musician) {
                player.getPacketDispatch().sendMessage("You are already resting.");
                return;
            }
            /*
             * Change the listening mode without restarting the current sitting animation.
             */
            restMusician = musician;
            if (musician != null) player.faceLocation(musician.getLocation());
            if (track >= 0) player.getMusicPlayer().playTemporaryTrack(track);
            else player.getMusicPlayer().stopTemporaryTrack();
            setVarp(player, Vars.VARP_MOVEMENT_RUN_REST_MODE_173, musician == null ? 3 : 4);
            return;
        }

        RestDefinition pose = REST_DATA[ThreadLocalRandom.current().nextInt(REST_DATA.length)];
        Animation begin = new Animation(pose.begin, Animator.Priority.HIGH);
        if (!player.animate(begin)) return;

        if (player.currentMovement != null && player.currentMovement.isRunning()) {
            player.currentMovement.stop();
        }
        player.getWalkingQueue().reset(false);
        PacketRepository.send(Encoders578.CLEAR_MINIMAP_FLAG, new PlayerContext(player));

        restDefinition = pose;
        restMusician = musician;
        resting = true;
        restEndUntil = -1;
        restBeginUntil = GameWorld.getTicks() + restDuration(begin, 4);
        setVarp(player, Vars.VARP_MOVEMENT_RUN_REST_MODE_173, musician == null ? 3 : 4);
        if (musician != null) player.faceLocation(musician.getLocation());
        if (track >= 0) player.getMusicPlayer().playTemporaryTrack(track);
        player.updateAppearance();
    }

    /**
     * Stops resting through the normal run-toggle handling, which plays the
     * stand-up animation when appropriate.
     */
    public void stopRest() {
        if (resting) setRunToggled(runToggled);
    }

    /**
     * End resting immediately when an action requires its own animation.
     * Walking continues to use stopRest() and the normal stand-up sequence.
     */
    public void interruptRest() {
        if (resting) {
            finishRest(false);
            setVarp(player, Vars.VARP_MOVEMENT_RUN_REST_MODE_173, runToggled ? 1 : 0);
        } else if (isStandingUpFromRest()) {
            restEndUntil = -1;
            player.animate(Animation.RESET);
        }
    }

    /**
     * Switch the initial action sequence to the persistent sitting.
     */
    public void updateRest() {
        if (!resting) return;
        Animation current = player.getAnimator().getAnimation();
        int currentId = current == null ? -1 : current.getId();
        if (isRestBlocked() || (restMusician != null && !canListenTo(restMusician))
                || currentId != (restBeginUntil == -1 ? -1 : restDefinition.begin)) {
            stopRest();
            return;
        }
        if (restBeginUntil != -1 && GameWorld.getTicks() >= restBeginUntil) {
            if (player.animate(Animation.RESET)) restBeginUntil = -1;
        }
    }

    /**
     * Allow a queued walk to start only after the stand-up sequence has played.
     */
    public boolean isStandingUpFromRest() {
        if (restEndUntil == -1) return false;
        Animation current = player.getAnimator().getAnimation();
        if (GameWorld.getTicks() >= restEndUntil || isRestBlocked()
                || current == null || current.getId() != restDefinition.end) {
            restEndUntil = -1;
            return false;
        }
        return true;
    }

    /**
     * Gets the duration of an animation in game ticks, using a fallback if its
     * definition is missing or has no usable duration.
     *
     * @param animation animation whose duration is being queried
     * @param fallback duration to use when the animation definition has no
     *                 usable duration
     * @return animation duration in ticks
     */
    private static int restDuration(Animation animation, int fallback) {
        AnimationDefinition sequence = animation.getDefinition();
        return sequence == null || sequence.getCycles() == 0 ? fallback : sequence.getFullDurationTicks();
    }

    /**
     * Whether the musician is visible and close enough to listen to.
     */
    public boolean canListenTo(NPC musician) {
        return musician.isActive() && !musician.isHidden(player)
                && musician.getDefinition().getVisibleMorphId(player) != -1
                && musician.getDefinition().getChildNPC(player).hasAction("Listen-to")
                && player.getLocation().withinDistance(musician.getLocation(), 2)
                && hasLineOfSight(player, musician);
    }

    /**
     * Checks whether the player's current state prevents resting.
     *
     * @return {@code true} if resting is blocked
     */
    private boolean isRestBlocked() {
        return player.inCombat() || player.isTeleporting() || player.getProperties().isTeleporting()
                || player.getLocks().isMovementLocked() || player.getLocks().isStationaryAnimationLocked()
                || player.getUpdateMasks().isForceMoveActive() || DeathTask.isDead(player)
                || player.getAppearance().getNpcId() != -1 || player.getAppearance().isRidingMinecart();
    }

    /**
     * Clears the resting state and, when requested and safe, plays the selected
     * pose's stand-up animation.
     *
     * @param standUp {@code true} to play the stand-up animation when possible
     */
    private void finishRest(boolean standUp) {
        if (!resting) return;
        Animation current = player.getAnimator().getAnimation();
        int currentId = current == null ? -1 : current.getId();
        boolean ownsAnimation = currentId == restDefinition.begin || (restBeginUntil == -1 && currentId == -1);
        resting = false;
        restMusician = null;
        player.getMusicPlayer().stopTemporaryTrack();
        restBeginUntil = -1;
        restEndUntil = -1;
        player.updateAppearance();

        // Never replace another action (combat, teleport, death, skill, etc.).
        if (!ownsAnimation) return;
        if (standUp && !isRestBlocked()) {
            Animation end = new Animation(restDefinition.end, Animator.Priority.HIGH);
            if (player.animate(end)) restEndUntil = GameWorld.getTicks() + restDuration(end, 2);
        } else if (currentId == restDefinition.begin) {
            player.animate(Animation.RESET);
        }
    }

    private double weight;
    private int brightness = 2;
    private int musicVolume;
    private int soundEffectVolume;
    private int areaSoundVolume;
    private boolean singleMouseButton;
    private boolean disableChatEffects;
    private boolean splitPrivateChat;
    private boolean acceptAid;
    private boolean runToggled;
    private int publicChatSetting = 0;
    private int privateChatSetting = 0;
    private int clanChatSetting = 0;
    private int tradeSetting = 0;
    private int assistSetting = 0;
    private boolean specialToggled;
    private int specialEnergy = 100;
    private int attackStyleIndex = 0;

    /**
     * Creates a settings manager for the player.
     *
     * @param player player whose settings this instance manages
     */
    public Settings(Player player) {
        this.player = player;
    }

    /**
     * Sends the player current settings to the client and refreshes chat
     * settings and run energy.
     */
    public void update() {
        setVarp(player, Vars.VARP_SETTINGS_BRIGHTNESS_166, brightness + 1);
        setVarp(player, Vars.VARP_SETTINGS_MUSIC_VOLUME_168, musicVolume);
        setVarp(player, Vars.VARP_SETTINGS_SOUND_EFFECT_VOLUME_169, soundEffectVolume);
        setVarp(player, Vars.VARP_SETTINGS_AREA_SOUND_VOLUME_872, areaSoundVolume);
        setVarp(player, Vars.VARP_SETTINGS_SINGLE_MOUSE_BUTTON_170, singleMouseButton ? 1 : 0);
        setVarp(player, Vars.VARP_SETTINGS_DISABLE_CHAT_EFFECTS_171, disableChatEffects ? 1 : 0);
        setVarp(player, Vars.VARP_SETTINGS_SPLIT_PRIVATE_CHAT_287, splitPrivateChat ? 1 : 0);
        setVarp(player, Vars.VARP_SETTINGS_ACCEPT_AID_427, acceptAid ? 1 : 0);
        setVarp(player, Vars.VARP_COMBAT_DISABLE_AUTO_RETALIATE_172, !player.getProperties().isRetaliating() ? 1 : 0);
        setVarp(player, Vars.VARP_MOVEMENT_RUN_REST_MODE_173, resting ? (isListeningToMusician() ? 4 : 3) : runToggled ? 1 : 0);
        setVarp(player, Vars.VARP_CHAT_CLAN_FILTER_1054, clanChatSetting);
        setVarp(player, Vars.VARP_CHAT_ASSIST_FILTER_1055, assistSetting);
        setVarp(player, Vars.VARP_COMBAT_SPECIAL_ATTACK_ENERGY_300, specialEnergy * 10);
        setVarp(player, Vars.VARP_COMBAT_ATTACK_STYLE_43, attackStyleIndex);
        player.getPacketDispatch().sendRunEnergy();
        updateChatSettings();
    }

    /**
     * Sets the selected attack style and updates the corresponding client varp.
     *
     * @param index attack style index
     */
    public void toggleAttackStyleIndex(int index) {
        this.attackStyleIndex = index;
        setVarp(player, Vars.VARP_COMBAT_ATTACK_STYLE_43, attackStyleIndex);
    }

    /**
     * Sends the current public, private, and trade chat filters to the client.
     */
    public void updateChatSettings() {
        player.getSession().write(new IoBuffer(ServerProt.CHAT_FILTER_SETTINGS).putA(publicChatSetting).putS(tradeSetting));
        player.getSession().write(new IoBuffer(ServerProt.PRIVATE_CHAT_FILTER).put(privateChatSetting));
    }

    /**
     * Updates the chat filters and sends them to the client if any value changed.
     *
     * @param pub public chat filter
     * @param priv private chat filter
     * @param trade trade chat filter
     */
    public void updateChatSettings(int pub, int priv, int trade) {
        boolean update = false;
        if (publicChatSetting != pub) {
            publicChatSetting = pub;
            update = true;
        }
        if (privateChatSetting != priv) {
            privateChatSetting = priv;
            update = true;
        }
        if (tradeSetting != trade) {
            tradeSetting = trade;
            update = true;
        }
        if (update) {
            updateChatSettings();
        }
    }

    /**
     * Stores the chat filter values without sending an update to the client.
     *
     * @param pub public chat filter
     * @param priv private chat filter
     * @param trade trade chat filter
     */
    public void setChatSettings(int pub, int priv, int trade) {
        publicChatSetting = pub;
        privateChatSetting = priv;
        tradeSetting = trade;
    }

    /**
     * Writes the player's settings to the buffer using the settings save format.
     *
     * @param buffer buffer to write to
     */
    public void save(ByteBuffer buffer) {
        buffer.put((byte) 1).put((byte) brightness).put((byte) musicVolume).put((byte) soundEffectVolume).put((byte) areaSoundVolume).put((byte) (singleMouseButton ? 1 : 0)).put((byte) (disableChatEffects ? 1 : 0)).put((byte) (splitPrivateChat ? 1 : 0)).put((byte) (acceptAid ? 1 : 0)).put((byte) (runToggled ? 1 : 0)).put((byte) publicChatSetting).put((byte) privateChatSetting).put((byte) clanChatSetting).put((byte) tradeSetting).put((byte) assistSetting).put(((byte) runEnergy));
        if (!player.getProperties().isRetaliating()) {
            buffer.put((byte) 2);
        }
        if (specialEnergy != 100) {
            buffer.put((byte) 3).put((byte) specialEnergy);
        }
        if (attackStyleIndex != 0) {
            buffer.put((byte) 4).put((byte) attackStyleIndex);
        }
        buffer.put((byte) 0);
    }

    /**
     * Loads the player's settings from the buffer using the settings save format.
     *
     * @param buffer buffer containing the saved settings
     */
    public void parse(ByteBuffer buffer) {
        int opcode;
        while ((opcode = buffer.get() & 0xFF) != 0) {
            switch (opcode) {
                case 1:
                    brightness = buffer.get();
                    musicVolume = buffer.get();
                    soundEffectVolume = buffer.get();
                    areaSoundVolume = buffer.get();
                    singleMouseButton = buffer.get() == 1;
                    disableChatEffects = buffer.get() == 1;
                    splitPrivateChat = buffer.get() == 1;
                    acceptAid = buffer.get() == 1;
                    runToggled = buffer.get() == 1;
                    publicChatSetting = buffer.get();
                    privateChatSetting = buffer.get();
                    clanChatSetting = buffer.get();
                    tradeSetting = buffer.get();
                    assistSetting = buffer.get();
                    runEnergy = buffer.get();
                    break;
                case 2:
                    player.getProperties().setRetaliating(false);
                    break;
                case 3:
                    specialEnergy = buffer.get() & 0xFF;
                    break;
                case 4:
                    attackStyleIndex = buffer.get();
                    break;
            }
        }
    }

    /**
     * Loads the player's settings from a JSON object.
     *
     * @param settingsData JSON object containing the saved settings
     */
    public void parse(JsonObject settingsData) {
        brightness = settingsData.get("brightness").getAsInt();
        musicVolume = settingsData.get("musicVolume").getAsInt();
        soundEffectVolume = settingsData.get("soundEffectVolume").getAsInt();
        areaSoundVolume = settingsData.get("areaSoundVolume").getAsInt();
        singleMouseButton = settingsData.get("singleMouse").getAsBoolean();
        disableChatEffects = settingsData.get("disableChatEffects").getAsBoolean();
        splitPrivateChat = settingsData.get("splitPrivate").getAsBoolean();
        acceptAid = settingsData.get("acceptAid").getAsBoolean();
        runToggled = settingsData.get("runToggled").getAsBoolean();
        publicChatSetting = settingsData.get("publicChatSetting").getAsInt();
        privateChatSetting = settingsData.get("privateChatSetting").getAsInt();
        clanChatSetting = settingsData.get("clanChatSetting").getAsInt();
        tradeSetting = settingsData.get("tradeSetting").getAsInt();
        assistSetting = settingsData.get("assistSetting").getAsInt();
        runEnergy = settingsData.get("runEnergy").getAsDouble();
        specialEnergy = settingsData.get("specialEnergy").getAsInt();
        attackStyleIndex = settingsData.get("attackStyle").getAsInt();
        player.getProperties().setRetaliating(settingsData.get("retaliation").getAsBoolean());
    }

    /**
     * Toggles the special attack bar and updates the client.
     */
    public void toggleSpecialBar() {
        setSpecialToggled(!specialToggled);
    }

    /**
     * Sets whether the special attack bar is enabled and updates the client.
     *
     * @param enable {@code true} to enable the special attack bar
     */
    public void setSpecialToggled(boolean enable) {
        specialToggled = enable;
        setVarp(player, Vars.VARP_COMBAT_SPECIAL_ATTACK_ACTIVE_301, specialToggled ? 1 : 0);
    }

    /**
     * @return {@code true} if the special attack bar is enabled
     */
    public boolean isSpecialToggled() {
        return specialToggled;
    }

    /**
     * Disables the special attack toggle and consumes the requested energy.
     *
     * @param amount amount of special energy to consume
     * @return {@code true} if the energy was available and consumed
     */
    public boolean drainSpecial(int amount) {
        if (!specialToggled) {
            return false;
        }
        setSpecialToggled(false);
        if (amount > specialEnergy) {
            player.getPacketDispatch().sendMessage("You do not have enough special attack energy left.");
            return false;
        }
        setSpecialEnergy(specialEnergy - amount);
        return true;
    }

    /**
     * Sets the player special attack energy and updates the client.
     *
     * @param value new special energy value
     */
    public void setSpecialEnergy(int value) {
        specialEnergy = value;
        setVarp(player, Vars.VARP_COMBAT_SPECIAL_ATTACK_ENERGY_300, specialEnergy * 10);
    }

    /**
     * @return the player current special attack energy
     */
    public int getSpecialEnergy() {
        return specialEnergy;
    }

    /**
     * Toggles whether the player automatically retaliates in combat.
     */
    public void toggleRetaliating() {
        player.getProperties().setRetaliating(!player.getProperties().isRetaliating());
        setVarp(player, Vars.VARP_COMBAT_DISABLE_AUTO_RETALIATE_172, !player.getProperties().isRetaliating() ? 1 : 0);
    }

    /**
     * Toggles the single-mouse-button setting and updates the client.
     */
    public void toggleMouseButton() {
        singleMouseButton = !singleMouseButton;
        setVarp(player, Vars.VARP_SETTINGS_SINGLE_MOUSE_BUTTON_170, singleMouseButton ? 1 : 0);
    }

    /**
     * Toggles chat effects and updates the client.
     */
    public void toggleChatEffects() {
        disableChatEffects = !disableChatEffects;
        setVarp(player, Vars.VARP_SETTINGS_DISABLE_CHAT_EFFECTS_171, disableChatEffects ? 1 : 0);
    }

    /**
     * Toggle split private chat.
     */
    public void toggleSplitPrivateChat() {
        splitPrivateChat = !splitPrivateChat;
        setVarp(player, Vars.VARP_SETTINGS_SPLIT_PRIVATE_CHAT_287, splitPrivateChat ? 1 : 0);
    }

    /**
     * Toggle accept aid.
     */
    public void toggleAcceptAid() {
        acceptAid = !acceptAid;
        setVarp(player, Vars.VARP_SETTINGS_ACCEPT_AID_427, acceptAid ? 1 : 0);
    }

    /**
     * Toggle run.
     */
    public void toggleRun() {
        setRunToggled(!runToggled);
    }

    /**
     * Sets whether running is enabled, ends any current rest session, and
     * updates the client.
     *
     * @param enabled {@code true} to enable running
     */
    public void setRunToggled(boolean enabled) {
        finishRest(true);
        runToggled = enabled;
        setVarp(player, Vars.VARP_MOVEMENT_RUN_REST_MODE_173, runToggled ? 1 : 0);
    }

    /**
     * Adjusts run energy by the specified amount and clamps it to the range
     * from 0 to 100.
     *
     * @param drain amount to subtract; a negative value restores energy
     */
    public void updateRunEnergy(double drain) {
        runEnergy -= drain;
        if (runEnergy < 0) {
            runEnergy = 0.0;
        } else if (runEnergy > 100) {
            runEnergy = 100.0;
        }
        player.getPacketDispatch().sendRunEnergy();
    }

    /**
     * Recalculates the player carried weight from inventory and equipment,
     * then updates the relevant interface elements.
     */
    public void updateWeight() {
        weight = 0.0;
        for (int i = 0; i < 28; i++) {
            Item item = player.getInventory().get(i);
            if (item == null) {
                continue;
            }
            double value = item.getDefinition().getConfiguration(ItemConfigParser.WEIGHT, 0.0);
            if (value > 0) {
                weight += value;
            }
        }
        for (int i = 0; i < 11; i++) {
            Item item = player.getEquipment().get(i);
            if (item == null) {
                continue;
            }
            weight += item.getDefinition().getConfiguration(ItemConfigParser.WEIGHT, 0.0);
        }
        player.getPacketDispatch().sendString((int) weight + " kg", 667, 32);
        player.getPacketDispatch().sendRunWeight();
    }

    /**
     * Gets weight.
     *
     * @return the weight
     */
    public double getWeight() {
        return weight;
    }

    /**
     * Gets brightness.
     *
     * @return the brightness
     */
    public int getBrightness() {
        return brightness;
    }

    /**
     * Sets brightness.
     *
     * @param brightness the brightness
     */
    public void setBrightness(int brightness) {
        this.brightness = brightness;
        setVarp(player, Vars.VARP_SETTINGS_BRIGHTNESS_166, brightness + 1);
    }

    /**
     * Gets music volume.
     *
     * @return the music volume
     */
    public int getMusicVolume() {
        return musicVolume;
    }

    /**
     * Sets music volume.
     *
     * @param musicVolume the music volume
     */
    public void setMusicVolume(int musicVolume) {
        this.musicVolume = musicVolume;
        setVarp(player, Vars.VARP_SETTINGS_MUSIC_VOLUME_168, musicVolume);
    }

    /**
     * Gets sound effect volume.
     *
     * @return the sound effect volume
     */
    public int getSoundEffectVolume() {
        return soundEffectVolume;
    }

    /**
     * Sets sound effect volume.
     *
     * @param soundEffectVolume the sound effect volume
     */
    public void setSoundEffectVolume(int soundEffectVolume) {
        this.soundEffectVolume = soundEffectVolume;
        setVarp(player, Vars.VARP_SETTINGS_SOUND_EFFECT_VOLUME_169, soundEffectVolume);
    }

    /**
     * Gets area sound volume.
     *
     * @return the area sound volume
     */
    public int getAreaSoundVolume() {
        return areaSoundVolume;
    }

    /**
     * Sets area sound volume.
     *
     * @param areaSoundVolume the area sound volume
     */
    public void setAreaSoundVolume(int areaSoundVolume) {
        this.areaSoundVolume = areaSoundVolume;
        setVarp(player, Vars.VARP_SETTINGS_AREA_SOUND_VOLUME_872, areaSoundVolume);
    }

    /**
     * Is single mouse button boolean.
     *
     * @return the boolean
     */
    public boolean isSingleMouseButton() {
        return singleMouseButton;
    }

    /**
     * Is disable chat effects boolean.
     *
     * @return the boolean
     */
    public boolean isDisableChatEffects() {
        return disableChatEffects;
    }

    /**
     * Is split private chat boolean.
     *
     * @return the boolean
     */
    public boolean isSplitPrivateChat() {
        return splitPrivateChat;
    }

    /**
     * Is accept aid boolean.
     *
     * @return the boolean
     */
    public boolean isAcceptAid() {
        return acceptAid;
    }

    /**
     * Is run toggled boolean.
     *
     * @return the boolean
     */
    public boolean isRunToggled() {
        return runToggled;
    }

    /**
     * Gets public chat setting.
     *
     * @return the public chat setting
     */
    public int getPublicChatSetting() {
        return publicChatSetting;
    }

    /**
     * Sets public chat setting.
     *
     * @param publicChatSetting the public chat setting
     */
    public void setPublicChatSetting(int publicChatSetting) {
        this.publicChatSetting = publicChatSetting;
        updateChatSettings();
    }

    /**
     * Gets private chat setting.
     *
     * @return the private chat setting
     */
    public int getPrivateChatSetting() {
        return privateChatSetting;
    }

    /**
     * Sets private chat setting.
     *
     * @param privateChatSetting the private chat setting
     */
    public void setPrivateChatSetting(int privateChatSetting) {
        this.privateChatSetting = privateChatSetting;
        updateChatSettings();
    }

    /**
     * Gets clan chat setting.
     *
     * @return the clan chat setting
     */
    public int getClanChatSetting() {
        return clanChatSetting;
    }

    /**
     * Sets clan chat setting.
     *
     * @param clanChatSetting the clan chat setting
     */
    public void setClanChatSetting(int clanChatSetting) {
        this.clanChatSetting = clanChatSetting;
        setVarp(player, Vars.VARP_CHAT_CLAN_FILTER_1054, clanChatSetting);
    }

    /**
     * Gets trade setting.
     *
     * @return the trade setting
     */
    public int getTradeSetting() {
        return tradeSetting;
    }

    /**
     * Sets trade setting.
     *
     * @param tradeSetting the trade setting
     */
    public void setTradeSetting(int tradeSetting) {
        this.tradeSetting = tradeSetting;
        updateChatSettings();
    }

    /**
     * Gets assist setting.
     *
     * @return the assist setting
     */
    public int getAssistSetting() {
        return assistSetting;
    }

    /**
     * Sets assist setting.
     *
     * @param assistSetting the assist setting
     */
    public void setAssistSetting(int assistSetting) {
        this.assistSetting = assistSetting;
        setVarp(player, Vars.VARP_CHAT_ASSIST_FILTER_1055, assistSetting);
        player.getInteraction().refreshAssistOption();
    }

    /**
     * Gets run energy.
     *
     * @return the run energy
     */
    public double getRunEnergy() {
        return runEnergy;
    }

    /**
     * Sets run energy.
     *
     * @param runEnergy the run energy
     */
    public void setRunEnergy(double runEnergy) {
        this.runEnergy = runEnergy;
    }

    /**
     * Gets attack style index.
     *
     * @return the attack style index
     */
    public int getAttackStyleIndex() {
        return attackStyleIndex;
    }

    /**
     * Sets attack style index.
     *
     * @param attackStyleIndex the attack style index
     */
    public void setAttackStyleIndex(int attackStyleIndex) {
        this.attackStyleIndex = attackStyleIndex;
    }

}
