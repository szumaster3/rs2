package core.game.node.entity.player.info;

import core.game.node.entity.npc.NPC;
import core.game.node.entity.player.Player;

import java.util.LinkedList;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Per-player rendering state.
 * @author Emperor
 */
public final class RenderInfo {
    // Allocated only for connected players. External slots retain their last region.
    public int[] playerPositions;
    public volatile byte[] playerPass;
    public boolean firstAppearance;
    private boolean preparedAppearance;
    private final List<NPC> localNpcs = new LinkedList<>();

    // Slots as last sent to the client. Node.index may change after a repository removal/reinsert.
    private final Map<Integer, Player> localPlayerIndices = new LinkedHashMap<>();
    private final Map<Integer, NPC> localNpcIndices = new LinkedHashMap<>();
    private boolean npcResetPending;

    public Map<Integer, Player> getLocalPlayerIndices() { return localPlayerIndices; }
    public Map<Integer, NPC> getLocalNpcIndices() { return localNpcIndices; }

    /**
     * Reconnect resets GPI but the 578 client retains its local NPC array.
     */
    public void requestNpcReset() { npcResetPending = true; }

    public boolean consumeNpcReset() {
        if (!npcResetPending) return false;
        npcResetPending = false;
        return true;
    }

    public void updateInformation() {
        preparedAppearance = false;
    }

    /**
     * Gets local npcs.
     *
     * @return the local npcs
     */
    public List<NPC> getLocalNpcs() {
        return localNpcs;
    }

    /**
     * Sets prepared appearance.
     *
     * @param prepared the prepared
     */
    public void setPreparedAppearance(boolean prepared) {
        this.preparedAppearance = prepared;
    }

    /**
     * Prepared appearance boolean.
     *
     * @return the boolean
     */
    public boolean preparedAppearance() {
        return preparedAppearance;
    }
}
