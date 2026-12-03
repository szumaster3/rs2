package core.game.world.update.flag.chunk;

import core.game.node.entity.Entity;
import core.game.node.entity.player.Player;
import core.game.node.item.GroundItem;
import core.game.world.update.flag.UpdateFlag;
import core.net.packet.IoBuffer;
import core.net.packet.out.Encoders578;
import core.net.packet.out.ZoneProt;

/**
 * Handles an item update flag.
 *
 * @author Emperor
 */
public final class ItemUpdateFlag extends UpdateFlag<Object> {

    /**
     * The construct update type.
     */
    public static final int CONSTRUCT_TYPE = 0;

    /**
     * The remove update type.
     */
    public static final int REMOVE_TYPE = 1;

    /**
     * The update amount update type.
     */
    public static final int UPDATE_AMOUNT_TYPE = 2;

    /** A formerly private item becomes public; its owner already has the stack. */
    public static final int REVEAL_TYPE = 3;

    /**
     * The ground item to update.
     */
    private final GroundItem item;

    /**
     * The update type
     */
    private final int type;

    /**
     * The old amount.
     */
    private final int oldAmount;
    private final int amount;

    /**
     * Constructs a new {@code ItemContext} {@code Object}.
     *
     * @param item The ground item to update.
     * @param type The update type.
     */
    public ItemUpdateFlag(GroundItem item, int type) {
        this(item, type, 0);
    }

    /**
     * Constructs a new {@code ItemContext} {@code Object}.
     *
     * @param item The ground item to update.
     * @param type The update type.
     */
    public ItemUpdateFlag(GroundItem item, int type, int oldAmount) {
        super(null);
        this.item = item;
        this.type = type;
        this.oldAmount = oldAmount;
        this.amount = item.getAmount();
    }

    @Override
    public void writeDynamic(IoBuffer buffer, Entity e) {
        if (!(e instanceof Player)) return;
        Player observer = (Player) e;
        if (type == REVEAL_TYPE) {
            if (item.droppedBy(observer)) return;
            Player owner = item.getDropper();
            // OBJ_REVEAL excludes the current client self index, not an account UID.
            // Since the owner has already been filtered, OBJ_ADD is sufficient
            // if no current owner index can safely be supplied.
            if (owner != null && owner.isActive() && owner.getIndex() != observer.getIndex()
                    && owner.getIndex() >= 1 && owner.getIndex() <= 2047) {
                ZoneProt.reveal(buffer, item.getId(), amount,
                        (item.getLocation().getChunkOffsetX() << 4) | item.getLocation().getChunkOffsetY(),
                        owner.getIndex());
                return;
            }
        }
        write(buffer);
    }

    @Override
    public void write(IoBuffer buffer) {
        if (isRemove()) {
            Encoders578.writeGroundItemRemoval(buffer, item);
        } else if (isConstruct() || type == REVEAL_TYPE) {
            Encoders578.writeGroundItemAddition(buffer, item, amount);
        } else {
            Encoders578.writeGroundItemAmount(buffer, item, oldAmount, amount);
        }
    }

    /**
     * Checks if we're removing the ground item.
     *
     * @return {@code True} if so.
     */
    public boolean isRemove() {
        return type == REMOVE_TYPE;
    }

    /**
     * Checks if we're constructing the ground item.
     *
     * @return {@code True} if so.
     */
    public boolean isConstruct() {
        return type == CONSTRUCT_TYPE;
    }

    /**
     * Checks if we're removing the ground item.
     *
     * @return {@code True} if so.
     */
    public boolean isAmountUpdate() {
        return type == UPDATE_AMOUNT_TYPE;
    }

    @Override
    public int data() {
        return 0;
    }

    @Override
    public int ordinal() {
        return 1;
    }

}
