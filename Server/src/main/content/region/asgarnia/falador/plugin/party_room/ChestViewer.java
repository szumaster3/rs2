package content.region.asgarnia.falador.plugin.party_room;

import core.api.ContainerListener;
import core.api.IfaceSettingsBuilder;
import core.game.component.CloseEvent;
import core.game.component.Component;
import core.game.container.Container;
import core.game.container.ContainerEvent;
import core.game.container.ContainerType;
import core.game.container.SortType;
import core.game.node.entity.player.Player;
import core.game.node.item.Item;
import core.game.node.item.GroundItemManager;
import core.net.packet.PacketRepository;
import core.net.packet.out.Encoders578;
import core.net.packet.out.PacketContext.ContainerContext;
import shared.consts.Components;
import shared.consts.Vars;

import static core.api.ContentAPIKt.setVarp;

/**
 * A chest viewer.
 *
 * @author Vexia
 */
public final class ChestViewer {

    static final int DEPOSIT_ITEMS_COMPONENT = 29;

    /**
     * The objects for the chest queue interface.
     */
    private static final Object[] BEING_DROPPED = new Object[]{"", "", "", "", "", "", "", "", "", -1, 0, 39, 6, 92, 647 << 16 | 28};

    /**
     * The objects for the dropping interface.
     */
    private static final Object[] READY_TO_DROP = new Object[]{"", "", "", "", "", "", "", "", "", -1, 0, 39, 6, 91, 647 << 16 | 27};

    /**
     * The objects for the accept interface.
     */
    private static final Object[] ACCEPT = new Object[]{"", "", "", "", "Withdraw-X", "Withdraw-All", "Withdraw-10", "Withdraw-5", "Withdraw-1", -1, 0, 4, 10, 90, 647 << 16 | 29};

    /**
     * The objects for the singletab.
     */
    private final static Object[] INV_OPTIONS = new Object[]{"", "", "", "", "Deposit-X", "Deposit-All", "Deposit-10", "Deposit-5", "Deposit", -1, 0, 7, 4, 94, 648 << 16};

    /**
     * The player viewing the chest.
     */
    private final Player player;

    /**
     * The container.
     */
    private final DepositContainer container;

    /**
     * Constructs a new {@Code ChestViewer} {@Code Object}
     *
     * @param player the player.
     */
    public ChestViewer(Player player) {
        this.player = player;
        this.container = new DepositContainer(player);
    }

    /**
     * Views the chest.
     */
    public ChestViewer view() {
        Component main = player.getInterfaceManager().open(new Component(Components.PARTYDROP_MAIN_RWT_647));
        if (main == null) {
            return null;
        }
        main.setCloseEvent(new ChestCloseEvent());
        player.addExtension(ChestViewer.class, this);
        player.getInterfaceManager().openSingleTab(new Component(Components.PARTYDROP_SIDE_RWT_648));
        player.getPacketDispatch().sendRunScript(150, "IviiiIsssssssss", ACCEPT);
        player.getPacketDispatch().sendRunScript(150, "IviiiIsssssssss", INV_OPTIONS);
        int settings = new IfaceSettingsBuilder().enableOptions(0, 1, 2, 3, 4).build();
        player.getPacketDispatch().sendIfaceSettings(settings, DEPOSIT_ITEMS_COMPONENT, main.id, 0, container.capacity() - 1);
        player.getPacketDispatch().sendIfaceSettings(settings, 0, Components.PARTYDROP_SIDE_RWT_648, 0, player.getInventory().capacity() - 1);
        container.open();
        setVarp(player, Vars.VARP_PARTY_ROOM_BALLOON_COUNT_1135, PartyRoomPlugin.getBalloonCountdown());
        update(0, null);
        update(1, null);
        return this;
    }

    /**
     * Updates the chest viewer.
     *
     * @param type  the type.
     * @param event the event.
     */
    public void update(int type, ContainerEvent event) {
        if (event == null) {
            switch (type) {
                case 0:
                    player.getPacketDispatch().sendRunScript(150, "IviiiIsssssssss", BEING_DROPPED);
                    PacketRepository.send(Encoders578.CONTAINER_PACKET, new ContainerContext(player, -1, -2, 92, PartyRoomPlugin.getPartyChest(), false));
                    break;
                case 1:
                    player.getPacketDispatch().sendRunScript(150, "IviiiIsssssssss", READY_TO_DROP);
                    PacketRepository.send(Encoders578.CONTAINER_PACKET, new ContainerContext(player, -1, -2, 91, PartyRoomPlugin.getChestQueue(), false));
                    break;
                case 2:
                    PacketRepository.send(Encoders578.CONTAINER_PACKET, new ContainerContext(player, -1, -2, 90, container, false));
                    break;
            }
        }
    }

    /**
     * Accepts the container.
     */
    public void accept() {
        Container queue = PartyRoomPlugin.getChestQueue();
        Container check = new Container(queue.capacity());
        check.addAll(queue);
        for (Item item : getContainer().toArray()) {
            if (item == null) continue;
            if (!check.hasSpaceFor(item) || !check.add(item, false)) {
                player.sendMessage("The chest is full.");
                return;
            }
        }
        queue.addAll(getContainer());
        getContainer().clear();
        update(2, null);
        PartyRoomPlugin.update(0, null);
        PartyRoomPlugin.update(1, null);
    }

    /**
     * Gets the container.
     *
     * @return the container
     */
    public DepositContainer getContainer() {
        return container;
    }

    /**
     * Gets the player.
     *
     * @return the player
     */
    public Player getPlayer() {
        return player;
    }

    /**
     * The close event for the chest interface.
     *
     * @author Vexia
     */
    public class ChestCloseEvent implements CloseEvent {

        /**
         * If the container has given back the items.
         */
        private boolean given = false;

        @Override
        public boolean close(Player player, Component c) {
            if (!given) {
                given = true;
                player.getInventory().getListeners().remove(container.listener);
                for (Item item : container.toArray()) {
                    if (item == null) continue;
                    int amount = Math.min(item.getAmount(), player.getInventory().getMaximumAdd(item));
                    if (amount > 0) {
                        Item returned = new Item(item.getId(), amount, item.getCharge());
                        if (!player.getInventory().add(returned)) amount = 0;
                    }
                    if (amount < item.getAmount()) {
                        GroundItemManager.create(new Item(item.getId(), item.getAmount() - amount, item.getCharge()), player);
                    }
                }
                container.clear();
                player.removeExtension(ChestViewer.class);
                player.getInterfaceManager().closeSingleTab();
                PartyRoomPlugin.getViewers().remove(player.getName());
            }
            return true;
        }

    }

    /**
     * The container used when depositng items.
     *
     * @author Vexia
     */
    public class DepositContainer extends Container {

        /**
         * The player.
         */
        private final Player player;

        /**
         * The party deposit listener.
         */
        private final PartyDepositListener listener;

        /**
         * Constructs a new {@Code DepositContainer} {@Code
         * Object}
         *
         * @param player the player.
         */
        public DepositContainer(Player player) {
            super(8, ContainerType.DEFAULT, SortType.ID);
            super.getListeners().add(listener = new PartyDepositListener(player));
            this.player = player;
        }

        /**
         * Opens the container.
         */
        public DepositContainer open() {
            player.getInventory().getListeners().add(listener);
            listener.refresh(this);
            return this;
        }

        /**
         * Adds an item to the container.
         *
         * @param slot   The item slot.
         * @param amount The amount.
         */
        public void addItem(int slot, int amount) {
            if (slot < 0 || slot >= player.getInventory().capacity() || amount < 1) {
                return;
            }
            Item item = player.getInventory().get(slot);
            if (item == null) {
                return;
            }
            int maximum = player.getInventory().getAmount(item);
            if (amount > maximum) {
                amount = maximum;
            }
            int maxCount = super.getMaximumAdd(item);
            if (amount > maxCount) {
                amount = maxCount;
                if (amount < 1) {
                    player.getPacketDispatch().sendMessage("You must accept the current items before adding any more.");
                    return;
                }
            }
            if (!item.getDefinition().isTradeable()) {
                player.getPacketDispatch().sendMessage("You can't add that item to the chest.");
                return;
            }
            if (moveItems(player.getInventory(), this, slot, amount)) {
                listener.update(this, null);
                player.getInventory().update();
                PartyRoomPlugin.update(0, null);
                PartyRoomPlugin.update(1, null);
            }
        }

        /**
         * Takes a item from the container and adds one to the inventory
         * container.
         *
         * @param slot   The slot.
         * @param amount The amount.
         */
        public void takeItem(int slot, int amount) {
            if (slot < 0 || slot >= super.capacity() || amount <= 0) {
                return;
            }
            Item item = super.get(slot);
            if (item == null) {
                return;
            }
            int realAmt = item.getAmount();
            if (!item.getDefinition().isStackable()) {
                for (Item i : container.toArray()) {
                    if (i == null) {
                        continue;
                    }
                    if (i != item && i.getId() == item.getId()) {
                        realAmt++;
                    }
                }
            }
            if (amount > realAmt) {
                amount = realAmt;
            }
            int maxCount = player.getInventory().getMaximumAdd(item);
            if (amount > maxCount) {
                amount = maxCount;
                if (maxCount < 1) {
                    player.getPacketDispatch().sendMessage("Not enough space in your inventory.");
                    return;
                }
            }
            if (moveItems(this, player.getInventory(), slot, amount)) {
                PacketRepository.send(Encoders578.CONTAINER_PACKET, new ContainerContext(player, -1, -2, 94, player.getInventory(), false));
            }
            PartyRoomPlugin.update(0, null);
            PartyRoomPlugin.update(1, null);
        }

        /**
         * Moves the selected item first, retaining the charge of each individual item.
         */
        private boolean moveItems(Container source, Container target, int slot, int amount) {
            Item selected = source.get(slot);
            int moved = 0;
            while (moved < amount && slot >= 0) {
                Item current = source.get(slot);
                if (current == null || current.getId() != selected.getId()) break;
                int count = current.getDefinition().isStackable() ? Math.min(amount - moved, current.getAmount()) : 1;
                Item transfer = new Item(current.getId(), count, current.getCharge());
                if (!target.hasSpaceFor(transfer) || !source.remove(transfer, slot, false)) break;
                if (!target.add(transfer, false)) {
                    source.add(transfer, false, slot);
                    break;
                }
                moved += count;
                slot = source.getSlot(selected);
            }
            source.update();
            target.update();
            return moved > 0;
        }

        /**
         * Listeners to the part deposit container.
         *
         * @author Vexia
         */
        private class PartyDepositListener implements ContainerListener {

            /**
             * The player reference.
             */
            private Player player;

            /**
             * Constructs a new {@code PartyDepsositContainer.java}
             * {@code Object}.
             *
             * @param player
             */
            public PartyDepositListener(Player player) {
                this.player = player;
            }

            @Override
            public void update(Container c, ContainerEvent event) {
                if (c == DepositContainer.this) {
                    ChestViewer.this.update(2, null);
                }
                PacketRepository.send(Encoders578.CONTAINER_PACKET, new ContainerContext(player, -1, -2, 94, player.getInventory(), false));
            }

            @Override
            public void refresh(Container c) {
                update(c, null);
            }
        }
    }

}
