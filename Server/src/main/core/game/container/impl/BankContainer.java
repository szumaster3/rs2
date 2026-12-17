package core.game.container.impl;

import core.api.ContainerListener;
import core.api.IfaceSettingsBuilder;
import core.game.container.access.InterfaceContainer;
import kotlin.ranges.IntRange;
import core.ServerConstants;
import core.cache.def.impl.DataMap;
import core.game.component.Component;
import core.game.container.*;
import core.game.node.entity.player.Player;
import core.game.node.item.Item;
import core.game.system.config.ItemConfigParser;
import core.game.world.GameWorld;
import core.net.packet.PacketRepository;
import core.net.packet.out.Encoders578;
import core.net.packet.out.PacketContext.ContainerContext;
import shared.consts.Components;
import shared.consts.Items;
import shared.consts.Vars;
import java.util.List;

import static core.api.ContentAPIKt.*;

/**
 * Represents the bank container.
 * @author Emperor
 */
public final class BankContainer extends Container {

	/**
	 * The deposit box interface id.
	 */
	public static final int DEPOSIT_BOX = Components.BANK_DEPOSIT_BOX_11;

	/**
	 * The main bank interface id.
	 */
	public static final int BANK_V2_MAIN = Components.BANK_V2_MAIN_762;

	/**
	 * The bank side interface id.
	 */
	public static final int BANK_V2_MAIN_SIDE = Components.BANK_V2_SIDE_763;

	private static final int TAB_HEADER_ENUM = 1613;

	/** Returns the server tab index for a static bank header, or -1 for other widgets. */
	public static int tabIndexForButton(int button) {
		if (button < 0 || button > 0xffff) return -1;
		int clientTab = DataMap.get(TAB_HEADER_ENUM).getInt((BANK_V2_MAIN << 16) | button);
		return clientTab >= 1 && clientTab <= TAB_SIZE - 2 ? clientTab - 1 : -1;
	}

	/**
	 * The bank child id.
	 */
	private static final int BANK_CHILD_ID = 64000;

	/**
	 * The bank container size.
	 */
	public static final int SIZE = ServerConstants.BANK_SIZE;

	/**
	 * The maximum amount of bank tabs.
	 */
	public static final int TAB_SIZE = 11;

	/**
	 * The main inv size.
	 */
	private static final int MAIN_CONTAINER_TYPE = 95;

	/**
	 * The side inv size.
	 */
	private static final int SIDE_CONTAINER_TYPE = 93;

	/**
	 * The inv size.
	 */
	private static final int SIDE_DEFAULT_CAPACITY = 28;
	
	/**
	 * The player reference.
	 */
	private Player player;

	/**
	 * The bank listener.
	 */
	private final BankListener listener;

	/**
	 * If the bank is open.
	 */
	private boolean open;
	private boolean retainSidePanel;
	
	/**
	 * The last x-amount entered.
	 */
	private int lastAmountX = 50;
	
	/**
	 * The current tab index.
	 */
	private int tabIndex = 10;
	
	/**
	 * The tab start indexes.
	 */
	private final int[] tabStartSlot = new int[TAB_SIZE];

	/**
	 * Construct a new {@code BankContainer} {@code Object}.
	 * @param player The player reference.
	 */
	public BankContainer(Player player) {
		super(SIZE, ContainerType.ALWAYS_STACK, SortType.HASH);
		super.register((ContainerListener) (listener = new BankListener(player)));
		this.player = player;
	}

	/**
	 * Method used to open the deposit box.
	 */
	public void openDepositBox() {
		Component component = player.getInterfaceManager().open(new Component(DEPOSIT_BOX));
		if (component == null) return;
		component.setCloseEvent((player, c) -> {
			player.getInterfaceManager().restoreTabs();
			return true;
		});
		player.getInterfaceManager().removeAllTabs();
		refreshDepositBoxInterface();
	}

	/**
	 * Invalidates the visual state of deposit box interface
	 * forcing the client to re-draw the items
	 */
	public void refreshDepositBoxInterface() {
		InterfaceContainer.generateItems(
				player,
				DEPOSIT_BOX,
				17,
				List.of("Deposit-X", "Deposit-All", "Deposit-10", "Deposit-5", "Deposit-1"),
				7,
				4,
				93
		);
	}

	/**
	 * Open the bank.
	 */
	public void open() {
		if (open) {
			return;
		}
		if (!player.getBankPinManager().isUnlocked() && !GameWorld.getSettings().isDevMode()) {
			player.getBankPinManager().openType(1);
			return;
		}
		Component bankComponent = openBankComponent(player);
		if (bankComponent == null) return;
		bankComponent.setCloseEvent((player, c) -> {
			BankContainer.this.close();
			return true;
		});
		if (!hasBankSidePanel(player)) {
			player.getInterfaceManager().openSingleTab(new Component(BANK_V2_MAIN_SIDE));
		}
		super.refresh();
		player.getInventory().refresh();
		player.getInventory().getListeners().add(listener);
		setVarp(player, Vars.VARP_BANK_LAST_X_AMOUNT_1249, lastAmountX);
        initializeNativeBankWidgets(player);
		open = true;
        content.region.other.tutorial_island.plugin.TutorialStage.onBankOpened(player);
	}
	
	public void open(Player player) {
		if (open) {
			return;
		}
		if (!player.getBankPinManager().isUnlocked() && !GameWorld.getSettings().isDevMode()) {
			player.getBankPinManager().openType(1);
			return;
		}
		Component bankComponent = openBankComponent(player);
		if (bankComponent == null) return;
		bankComponent.setCloseEvent((player1, c) -> {
			BankContainer.this.close();
			return true;
		});
		if (!hasBankSidePanel(player)) {
			player.getInterfaceManager().openSingleTab(new Component(BANK_V2_MAIN_SIDE));
		}
		refresh(listener);
		player.getInventory().refresh();
		player.getInventory().getListeners().add(player.getBank().listener);
		setVarp(player, Vars.VARP_BANK_LAST_X_AMOUNT_1249, lastAmountX);
        initializeNativeBankWidgets(player);
		open = true;
        content.region.other.tutorial_island.plugin.TutorialStage.onBankOpened(player);
	}

    /**
	 * Opens the bank help interface without detaching the inventory side panel.
	 */
    public Component openHelp() {
        if (!open || !player.getInterfaceManager().hasMainComponent(BANK_V2_MAIN)) return null;
        retainSidePanel = hasBankSidePanel(player);
        try {
            Component help = player.getInterfaceManager().openComponent(Components.BANK_V2_HELP_767);
            if (help != null && help.id == Components.BANK_V2_HELP_767) {
                if (retainSidePanel) {
                    player.getPacketDispatch().sendIfaceSettings(0, 0, BANK_V2_MAIN_SIDE, 0, SIDE_DEFAULT_CAPACITY - 1);
                }
                help.setCloseEvent((viewer, component) -> {
                    if (!retainSidePanel && hasBankSidePanel(viewer)) viewer.getInterfaceManager().closeSingleTab();
                    return true;
                });
            }
            return help;
        } finally {
            retainSidePanel = false;
        }
    }

    private Component openBankComponent(Player viewer) {
        retainSidePanel = viewer.getInterfaceManager().hasMainComponent(Components.BANK_V2_HELP_767)
                && hasBankSidePanel(viewer);
        try {
            return viewer.getInterfaceManager().openComponent(BANK_V2_MAIN);
        } finally {
            retainSidePanel = false;
        }
    }

    private boolean hasBankSidePanel(Player viewer) {
        Component side = viewer.getInterfaceManager().getSingleTab();
        return side != null && side.id == BANK_V2_MAIN_SIDE;
    }

    /** Shared 578 bank widget setup for normal and explicit-player opens. */
    private void initializeNativeBankWidgets(Player viewer) {
        int bankSettings = new IfaceSettingsBuilder().enableOptions(new IntRange(0, 6)).enableOption(9)
                .enableSlotSwitch().setInterfaceEventsDepth(2).build();
        viewer.getPacketDispatch().sendIfaceSettings(bankSettings, 87, 762, 0, SIZE - 1);
        // script1448 creates graphic children directly under 763:0; one parent is sufficient.
        int sideSettings = new IfaceSettingsBuilder().enableOptions(new IntRange(0, 5)).enableOption(9)
                .enableSlotSwitch().setInterfaceEventsDepth(1).build();
        viewer.getPacketDispatch().sendIfaceSettings(sideSettings, 0, 763, 0, 27);
        viewer.getPacketDispatch().sendRunScript(1451, "");
    }

	/**
	 * Closes the bank.
	 */
	public void close() {
		open = false;
		player.getInventory().getListeners().remove(listener);
		if (!retainSidePanel) player.getInterfaceManager().closeSingleTab();
		player.removeAttribute("search");
	}

	/**
	 * Adds an item to the bank container.
	 * @param slot The item slot.
	 * @param amount The amount.
	 */
	public void addItem(int slot, int amount) {
		if (slot < 0 || slot > player.getInventory().capacity() || amount < 1) {
			return;
		}
		Item item = player.getInventory().get(slot);
		if (item == null) {
			return;
		}

		if (!item.getDefinition().getConfiguration(ItemConfigParser.BANKABLE, true)) {
			player.sendMessage("A magical force prevents you from banking this item.");
			return;
		}

		// Each spicy stew has its own seasoning stored in the item charge.
		if (item.getId() == Items.SPICY_STEW_7479 && amount > 1) {
			int remaining = amount;
			addItem(slot, 1);
			if (player.getInventory().get(slot) == item) return;
			remaining--;
			for (int i = 0; i < player.getInventory().capacity() && remaining > 0; i++) {
				Item stew = player.getInventory().get(i);
				if (stew == null || stew.getId() != Items.SPICY_STEW_7479) continue;
				addItem(i, 1);
				if (player.getInventory().get(i) == stew) break;
				remaining--;
			}
			return;
		}

		int maximum = player.getInventory().getAmount(item);
		if (amount > maximum) {
			amount = maximum;
		}

		item = new Item(item.getId(), amount, item.getCharge());
		boolean unnote = !item.getDefinition().isUnnoted();

		Item add = unnote ? new Item(item.getDefinition().getNoteId(), amount, item.getCharge()) : item;
		if (unnote && !add.getDefinition().isUnnoted()) {
			add = item;
		}

		int maxCount = super.getMaximumAdd(add);
		if (amount > maxCount) {
			add.setAmount(maxCount);
			item.setAmount(maxCount);
			if (maxCount < 1) {
				player.getPacketDispatch().sendMessage("There is not enough space left in your bank.");
				return;
			}
		}

		if (player.getInventory().remove(item, slot, false)) {
			int preferredSlot = -1;
			if (tabIndex != 0 && tabIndex != 10 && !super.contains(add.getId(), 1)) {
				preferredSlot = tabStartSlot[tabIndex] + getItemsInTab(tabIndex);
				insert(freeSlot(), preferredSlot, false);
				increaseTabStartSlots(tabIndex);
			}
			super.add(add, true, preferredSlot);
			player.getInventory().update();
		}
	}

	/**
	 * Takes a item from the bank container and adds one to the inventory
	 * container.
	 * @param slot The slot.
	 * @param amount The amount.
	 */
	public void takeItem(int slot, int amount) {
		if (slot < 0 || slot > super.capacity() || amount <= 0) {
			return;
		}
		Item item = get(slot);
		if (item == null) {
			return;
		}
		if (amount > item.getAmount()) {
			amount = item.getAmount(); // It always stacks in the bank.
		}
		item = new Item(item.getId(), amount, item.getCharge());
		int noteId = item.getDefinition().getNoteId();
		Item add = isNoteItems() && noteId > 0 ? new Item(noteId, amount, item.getCharge()) : item;
		int maxCount = player.getInventory().getMaximumAdd(add);
		if (amount > maxCount) {
			item.setAmount(maxCount);
			add.setAmount(maxCount);
			if (maxCount < 1) {
				player.getPacketDispatch().sendMessage("Not enough space in your inventory.");
				return;
			}
		}
		if (isNoteItems() && noteId < 0) {
			player.getPacketDispatch().sendMessage("This item can't be withdrawn as a note.");
			add = item;
		}
		if (super.remove(item, slot, false)) {
			player.getInventory().add(add, false);
		}
		if (get(slot) == null) {
			int tabId = getTabByItemSlot(slot);
			decreaseTabStartSlots(tabId);
			shift();
		} else update();
		player.getInventory().update();
	}

	/**
	 * Updates the last x-amount entered.
	 * @param amount The amount to set.
	 */
	public void updateLastAmountX(int amount) {
		this.lastAmountX = amount;
		setVarp(player, Vars.VARP_BANK_LAST_X_AMOUNT_1249, amount);
	}
	
	/**
	 * Gets the tab the item slot is in.
	 * @param itemSlot The item slot.
	 * @return The tab index.
	 */
	public int getTabByItemSlot(int itemSlot) {
		int tabId = 0;
		for (int i = 0; i < tabStartSlot.length; i++) {
			if (itemSlot >= tabStartSlot[i]) {
				tabId = i;
			}
		}
		return tabId;
	}
	
	/**
	 * Increases a tab's start slot.
	 * @param startId The start id.
	 */
	public void increaseTabStartSlots(int startId) {
		for (int i = startId + 1; i < tabStartSlot.length; i++) {
			tabStartSlot[i]++;
		}
	}

	/**
	 * Decreases a tab's start slot.
	 * @param startId The start id.
	 */
	public void decreaseTabStartSlots(int startId) {
		if (startId == 10) {
			return;
		}
		for (int i = startId + 1; i < tabStartSlot.length; i++) {
			tabStartSlot[i]--;
		}
		if (getItemsInTab(startId) == 0) {
			collapseTab(startId);
		}
	}
	
	/**
	 * Gets the array index for a tab.
	 * @param tabId The tab id.
	 * @return The array index.
	 */
	public static int getArrayIndex(int tabId) {
		if (tabId == 41 || tabId == 74) {
			return 10;
		}
		int base = 39;
		for (int i = 1; i < 10; i++) {
			if (tabId == base) {
				return i;
			}
			base -= 2;
		}
		return -1;
	}
	
	/**
	 * Sends the bank space values on the interface.
	 */
	public void sendBankSpace() {
		setVarc(player, Vars.VARC_BANK_USED_SLOTS_192, capacity() - freeSlots());
	}
	
	/**
	 * Collapses a tab.
	 * @param tabId The tab index.
	 */
	public void collapseTab(int tabId) {
		int size = getItemsInTab(tabId);
		Item[] tempTabItems = new Item[size];
		for (int i = 0; i < size; i++) {
			tempTabItems[i] = get(tabStartSlot[tabId] + i);
			replace(null, tabStartSlot[tabId] + i, false);
		}
		shift();
		for (int i = tabId; i < tabStartSlot.length - 1; i++) {
			tabStartSlot[i] = tabStartSlot[i + 1] - size;
		}
		tabStartSlot[10] = tabStartSlot[10] - size;
		for (int i = 0; i < size; i++) {
			int slot = freeSlot();
			replace(tempTabItems[i], slot, false);
		}
		refresh(); //We only refresh once.
	}
	
	/**
	 * Sets the tab configs.
	 */
    public void moveToTab(int fromSlot, int destinationTab, int destinationSlot) {
        if (!open || fromSlot < 0 || fromSlot >= capacity() || get(fromSlot) == null) return;
        if ((destinationTab < 1 || destinationTab > 8) && destinationTab != 10) return;
        int sourceTab = getTabByItemSlot(fromSlot);
        if ((sourceTab < 1 || sourceTab > 8) && sourceTab != 10) return;
        if (sourceTab == destinationTab) return;
        int last = capacity() - 1;
        while (last >= 0 && get(last) == null) last--;
        // The tab layout assumes contiguous occupied slots and monotonic boundaries.
        for (int i = 0; i <= last; i++) if (get(i) == null) return;
        for (int i = 1; i < tabStartSlot.length; i++) {
            if (tabStartSlot[i] < tabStartSlot[i - 1] || tabStartSlot[i] > last + 1) return;
        }
        int start = tabStartSlot[destinationTab];
        int end = destinationTab == 10 ? last + 1 : tabStartSlot[destinationTab + 1];
        int boundary = destinationSlot < 0 ? end : destinationSlot;
        if (boundary < start || boundary > end) return;
        int to = boundary > fromSlot ? boundary - 1 : boundary;
        if (to < 0 || to > last) return;
        insert(fromSlot, to, false);
        // Moving between tabs changes the boundary count, not the item count.
        increaseTabStartSlots(destinationTab);
        decreaseTabStartSlots(sourceTab);
        setTabConfigurations();
        refresh();
    }

	public void setTabConfigurations() {
		for (int i = 0; i < 8; i++) {
			setVarbit(player, 4885 + i, getItemsInTab(i + 1));
		}
	}

	/**
	 * Gets the amount of items in one tab.
	 * @param tabId The tab index.
	 * @return The amount of items in this tab.
	 */
	public int getItemsInTab(int tabId) {
		return tabStartSlot[tabId + 1] - tabStartSlot[tabId];
	}

	/**
	 * Checks if the item can be added.
	 * @param item the item.
	 * @return {@code True} if so.
	 */
	public boolean canAdd(Item item) {
		return item.getDefinition().getConfiguration(ItemConfigParser.BANKABLE, true);
	}

	/**
	 * Gets the last x-amount.
	 * @return The last x-amount.
	 */
	public int getLastAmountX() {
		return lastAmountX;
	}

	/**
	 * If items have to be noted.
	 * @return If items have to be noted {@code true}.
	 */
	public boolean isNoteItems() {
		return getVarp(player, Vars.VARP_IFACE_BANK_NOTE_MODE_115) == 1;
	}

	/**
	 * Set if items have to be noted.
	 * @param noteItems If items have to be noted {@code true}.
	 */
	public void setNoteItems(boolean noteItems) {
		setVarp(player, Vars.VARP_IFACE_BANK_NOTE_MODE_115, noteItems ? 1 : 0, true);
	}

	/**
	 * Gets the tabStartSlot value.
	 * @return The tabStartSlot.
	 */
	public int[] getTabStartSlot() {
		return tabStartSlot;
	}

	/**
	 * Gets the tabIndex value.
	 * @return The tabIndex.
	 */
	public int getTabIndex() {
		return tabIndex;
	}

	/**
	 * Sets the tabIndex value.
	 * @param tabIndex The tabIndex to set.
	 */
	public void setTabIndex(int tabIndex) {
		this.tabIndex = tabIndex == 0 ? 10 : tabIndex;
		setVarbit(player, Vars.VARBIT_BANK_SELECTED_TAB_4893, tabIndex + 1);
		setAttribute(player, "bank:lasttab", tabIndex);
	}

	/**
	 * Sets the insert items value.
	 * @param insertItems The insert items value.
	 */
	public void setInsertItems(boolean insertItems) {
		setVarp(player, Vars.VARP_IFACE_BANK_INSERT_MODE_304, insertItems ? 1 : 0, true);
	}
	
	/**
	 * Gets the insert items value.
	 * @return {@code True} if inserting items mode is enabled.
	 */
	public boolean isInsertItems() {
		return getVarp(player, Vars.VARP_IFACE_BANK_INSERT_MODE_304) == 1;
	}
	
	/**
	 * Checks if the bank is opened.
	 * @return {@code True} if so.
	 */
	public boolean isOpen() {
		return open;
	}

	/**
	 * Listens to the bank container.
	 * @author Emperor
	 */
	private static class BankListener implements ContainerListener {

		/**
		 * The player reference.
		 */
		private Player player;

		/**
		 * Construct a new {@code BankListener} {@code Object}.
		 * @param player The player reference.
		 */
		public BankListener(Player player) {
			this.player = player;
		}

		@Override
		public void update(Container c, ContainerEvent event) {
			if (event.isClear()) {
				refresh(c);
				return;
			}
			if (c instanceof BankContainer) {
				PacketRepository.send(Encoders578.CONTAINER_PACKET, new ContainerContext(player, 762, 64000, 95, event.getItems(), false, event.getSlots()));
				player.getBank().setTabConfigurations();
				player.getBank().sendBankSpace();
			} else {
				PacketRepository.send(Encoders578.CONTAINER_PACKET, new ContainerContext(player, 763, 64000, 93, event.getItems(), false, event.getSlots()));
			}
		}

		@Override
		public void refresh(Container c) {
			if (c instanceof BankContainer) {
				PacketRepository.send(Encoders578.CONTAINER_PACKET, new ContainerContext(player, 762, 64000, 95, c.toArray(), c.capacity(), false));
				player.getBank().setTabConfigurations();
				player.getBank().sendBankSpace();
			} else {
				PacketRepository.send(Encoders578.CONTAINER_PACKET, new ContainerContext(player, 763, 64000, 93, c.toArray(), 28, false));
			}
		}
	}
}
