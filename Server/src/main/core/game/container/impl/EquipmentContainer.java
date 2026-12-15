package core.game.container.impl;

import core.api.ContainerListener;
import core.game.container.Container;
import core.game.container.ContainerEvent;
import core.game.interaction.InteractionListeners;
import core.game.node.entity.combat.equipment.WeaponInterface;
import core.game.node.entity.player.Player;
import core.game.node.item.Item;
import core.game.system.config.ItemConfigParser;
import core.game.world.GameWorld;
import core.net.packet.PacketRepository;
import core.net.packet.out.Encoders578;
import core.net.packet.out.PacketContext.ContainerContext;
import core.plugin.Plugin;
import org.jetbrains.annotations.Nullable;
import shared.consts.Components;
import shared.consts.Items;
import shared.consts.Vars;

import java.util.ArrayList;

import static core.api.ContentAPIKt.setVarp;

/**
 * Represents the equipment container.
 *
 * @author Emperor
 */
public final class EquipmentContainer extends Container {
    /**
     * The equipment slots.
     */
    public static final int SLOT_HAT = 0, SLOT_CAPE = 1, SLOT_AMULET = 2, SLOT_WEAPON = 3, SLOT_CHEST = 4, SLOT_SHIELD = 5, SLOT_LEGS = 7, SLOT_HANDS = 9, SLOT_FEET = 10, SLOT_RING = 12, SLOT_ARROWS = 13;

    /**
     * The bonus names.
     */
    private static final String[] BONUS_NAMES = {"Stab: ", "Slash: ", "Crush: ", "Magic: ", "Ranged: ", "Stab: ", "Slash: ", "Crush: ", "Magic: ", "Ranged: ", "Summoning: ", "Strength: ", "Prayer: "};

    /**
     * The player.
     */
    private final Player player;

    /**
     * Constructs a new {@code EquipmentContainer} {@code Object}.
     *
     * @param player The player.
     */
    public EquipmentContainer(Player player) {
        super(14);
        this.player = player;
        register(new EquipmentListener(player));
    }

    @Override
    public boolean add(Item item, boolean fire) {
        return add(item, fire, true);
    }

    /**
     * Adds an item to the equipment container.
     *
     * @param item          The item to add.
     * @param fire          If we should refresh.
     * @param fromInventory If the item is being equipped from the inventory.
     * @return {@code True} if succesful, {@code false} if not.
     */
    public boolean add(Item item, boolean fire, boolean fromInventory) {
        return add(item, player.getInventory().getSlot(item), fire, fromInventory);
    }

    /**
     * Adds an item to the equipment container.
     *
     * @param newItem       The item to add.
     * @param inventorySlot The inventory slot of the item to add.
     * @param fire          If we should refresh.
     * @param fromInventory If the item is being equipped from the inventory.
     * @return {@code True} if succesful, {@code false} if not.
     */
    public boolean add(Item newItem, int inventorySlot, boolean fire, boolean fromInventory) {
        int equipmentSlot = newItem.getDefinition().getConfiguration(ItemConfigParser.EQUIP_SLOT, -1);
        if (!isEquippable(newItem, equipmentSlot)) return false;

        ArrayList<Item> itemsToRemove = new ArrayList<>();

        Item currentItem = super.get(equipmentSlot);
        if (currentItem != null) itemsToRemove.add(currentItem);

        Item secondaryEquip = getSecondaryEquipIfApplicable(newItem, equipmentSlot);
        if (secondaryEquip != null) itemsToRemove.add(secondaryEquip);

        if (fromInventory && !player.getInventory().remove(newItem, inventorySlot, true)) {
            return false;
        }

        if (!itemsToRemove.isEmpty()) {
            ArrayList<Item> invalidatedEntries = new ArrayList<>();
            for (Item current : itemsToRemove) {
                if (current.getId() == newItem.getId() && current.getDefinition().isStackable()) {
                    addStackableItemToExistingStack(newItem, fromInventory, equipmentSlot, current);
                    invalidatedEntries.add(current);
                }
            }
            itemsToRemove.removeAll(invalidatedEntries);

            if (itemsToRemove.isEmpty()) {
                return true;
            }

            boolean successfullyRemovedAll = tryUnequipCurrent(itemsToRemove, newItem, inventorySlot);

            if (!successfullyRemovedAll) {
                if (fromInventory)
                    player.getInventory().add(newItem); //add the item back in case we weren't able to remove the currently equipped item(s)
                return false;
            }
        }

        // 884:0 derives the weapon name from inv_94 via CS2 script1132/1133.
        // Royal frog clothing changes to match the wearer only after a successful equip.
        int costumeId = newItem.getId();
        if (player.isMale() && (costumeId == 6186 || costumeId == 6187)) {
            newItem = new Item(costumeId - 2, newItem.getAmount(), newItem.getCharge());
        } else if (!player.isMale() && (costumeId == 6184 || costumeId == 6185)) {
            newItem = new Item(costumeId + 2, newItem.getAmount(), newItem.getCharge());
        }

        // Convert weight-reducing equipment to its worn variant.
        newItem = toWornVariant(newItem);

        super.replace(newItem, equipmentSlot, fire);
        return true;
    }

    /**
     * Determines if an item can be equipped.
     *
     * @param newItem The item to check.
     * @param slot    The slot where the item would be equipped.
     * @return {@code true} if the item can be equipped, otherwise {@code false}.
     */
    private boolean isEquippable(Item newItem, int slot) {
        if (slot < 0) {
            return false;
        }
        return newItem.getDefinition().hasRequirement(player, true, true);
    }

    private boolean tryUnequipCurrent(ArrayList<Item> current, Item newItem, int preferredSlot) {
        if (current.isEmpty()) return true;
        int freeSlots = player.getInventory().freeSlots();
        int neededSlots = getNeededSlotsToUnequip(current);

        boolean hasSpaceForUnequippedItems = freeSlots >= neededSlots;

        if (!hasSpaceForUnequippedItems) {
            player.getPacketDispatch().sendMessage("Not enough space in your inventory!");
            return false;
        }

        boolean listenersSayWeCanUnequip = runUnequipHooks(current, newItem);

        boolean allRemoved = true;
        for (Item item : current) {
            if (!remove(item)) {
                allRemoved = false;
                break;
            }
        }

        boolean allAdded = allRemoved;
        if (allRemoved) {
            for (Item item : current) {
                if (!player.getInventory().add(toBaseVariant(item), true, preferredSlot)) {
                    allAdded = false;
                    break;
                }
            }
        }

        if (listenersSayWeCanUnequip && allRemoved && allAdded) return true;
        else {
            //put things back if we couldn't remove everything
            for (Item item : current) {
                if (!containsItem(item)) {
                    add(item);
                }
            }
        }

        return false;
    }

    private int getNeededSlotsToUnequip(ArrayList<Item> current) {
        int neededSlots = 0;

        for (Item item : current) {
            if (!item.getDefinition().isStackable()) {
                neededSlots++;
            } else {
                if (player.getInventory().getAmount(item.getId()) == 0) {
                    neededSlots++;
                }
            }
        }
        return neededSlots;
    }

    /**
     * Determines if a secondary item needs to be unequipped when equipping the given item.
     * This applies primarily to two-handed weapons and shields.
     *
     * @param newItem       The item being equipped.
     * @param equipmentSlot The slot where the item is being equipped.
     * @return The secondary item to unequip if applicable, or {@code null} if none.
     */
    @Nullable
    private Item getSecondaryEquipIfApplicable(Item newItem, int equipmentSlot) {
        Item secondaryEquipItem = null;
        if (newItem.getDefinition().getConfiguration(ItemConfigParser.TWO_HANDED, false)) {
            secondaryEquipItem = get(SLOT_SHIELD);
        } else if (equipmentSlot == SLOT_SHIELD) {
            Item inSlot = player.getEquipment().get(SLOT_WEAPON);
            if (inSlot != null && inSlot.getDefinition().getConfiguration(ItemConfigParser.TWO_HANDED, false))
                secondaryEquipItem = get(SLOT_WEAPON);
        }
        return secondaryEquipItem;
    }

    private boolean runUnequipHooks(ArrayList<Item> currentItems, Item newItem) {
        boolean canContinue = true;

        for (Item currentItem : currentItems) {
            Plugin<Object> plugin = currentItem.getDefinition().getConfiguration("equipment", null);
            if (plugin != null) {
                Object object = plugin.fireEvent("unequip", player, currentItem, newItem);
                if (object != null && !((Boolean) object)) {
                    canContinue = false;
                    break;
                }
            }

            canContinue = InteractionListeners.run(currentItem.getId(), player, currentItem, false);

            if (!canContinue) break;
        }

        return canContinue;
    }

    private void addStackableItemToExistingStack(Item item, boolean fromInventory, int slot, Item current) {
        int amount = getMaximumAdd(item);
        if (item.getAmount() > amount) {
            amount += current.getAmount();
        } else {
            amount = current.getAmount() + item.getAmount();
        }
        Item transferItem = new Item(current.getId(), amount);
        if (fromInventory) {
            player.getInventory().remove(transferItem);
        }
        replace(transferItem, slot);
    }

    /**
     * Listens to the equipment container.
     *
     * @author Emperor
     */
    private static class EquipmentListener implements ContainerListener {

        /**
         * The player.
         */
        private final Player player;

        /**
         * Constructs a new {@code EquipmentContainer} {@code Object}.
         *
         * @param player The player.
         */
        public EquipmentListener(Player player) {
            this.player = player;
        }

        @Override
        public void update(Container c, ContainerEvent event) {
            if (event.isClear()) {
                refresh(c);
                return;
            }
            int[] slots = event.getSlots();
            PacketRepository.send(Encoders578.CONTAINER_PACKET, new ContainerContext(player, 387, 28, 94, event.getItems(), false, slots));
            update(c);
            boolean updateDefenceAnimation = false;
            for (int slot : slots) {
                if (slot == EquipmentContainer.SLOT_WEAPON) {
                    player.getProperties().setAttackSpeed(c.getNew(slot).getDefinition().getConfiguration(ItemConfigParser.ATTACK_SPEED, 4));
                    WeaponInterface inter = player.getExtension(WeaponInterface.class);
                    if (inter == null) {
                        break;
                    }
                    inter.updateInterface();
                    updateDefenceAnimation = true;
                } else if (slot == EquipmentContainer.SLOT_SHIELD) {
                    updateDefenceAnimation = true;
                }
            }
            if (updateDefenceAnimation) {
                player.getProperties().updateDefenceAnimation();
            }
        }

        @Override
        public void refresh(Container c) {
            player.getProperties().setAttackSpeed(c.getNew(3).getDefinition().getConfiguration(ItemConfigParser.ATTACK_SPEED, 4));
            WeaponInterface inter = player.getExtension(WeaponInterface.class);
            if (inter != null) {
                inter.updateInterface();
            }
            PacketRepository.send(Encoders578.CONTAINER_PACKET, new ContainerContext(player, 387, 28, 94, c.toArray(), 14, false));
            update(c);
            player.getProperties().updateDefenceAnimation();
        }

        /**
         * Updates the bonuses, weight, animations.
         *
         * @param c The container.
         */
        public void update(Container c) {
            if (c.getAsId(SLOT_SHIELD) != 11283 && player.getAttribute("dfs_spec", false)) {
                player.removeAttribute("dfs_spec");
                player.getProperties().getCombatPulse().setHandler(null);
                if (!player.getSettings().isSpecialToggled()) {
                    setVarp(player, Vars.VARP_COMBAT_SPECIAL_ATTACK_ACTIVE_301, 0);
                }
            }
            player.getAppearance().setAnimations();
            player.updateAppearance();
            player.getSettings().updateWeight();
            updateBonuses(player);
        }
    }

    /**
     * Updates the bonuses.
     *
     * @param player The player.
     */
    public static void updateBonuses(Player player) {
        int[] bonuses = new int[15];
        for (Item item : player.getEquipment().toArray()) {
            if (item != null) {
                int[] bonus = item.getDefinition().getConfiguration(ItemConfigParser.BONUS, new int[15]);
                for (int i = 0; i < bonus.length; i++) {
                    bonuses[i] += bonus[i];
                }
            }
        }

        Item shield = player.getEquipment().get(SLOT_SHIELD);
        if (shield != null && shield.getId() == 11283) {
            int increase = shield.getCharge() / 20;
            bonuses[5] += increase;
            bonuses[6] += increase;
            bonuses[7] += increase;
            bonuses[9] += increase;
            bonuses[10] += increase;
        }

        player.getProperties().setBonuses(bonuses);
        if (player.getInterfaceManager().hasMainComponent(Components.EQUIP_SCREEN2_667)) {
            update(player);
        }
    }

    /**
     * Updates the equipment stats interface.
     *
     * @param player The player to update for.
     */
    public static void update(Player player) {
        int[] bonuses = player.getProperties().getBonuses();
        // Cache 578 interface_667: attack 36..40, defence 41..46, other 48..51.
        for (int index = 0; index < 11; index++) {
            sendBonus(player, 36 + index, BONUS_NAMES[index], bonuses[index], "");
        }
        sendBonus(player, 48, "Strength: ", bonuses[11], "");
        sendBonus(player, 49, "Ranged Str.: ", bonuses[14], "");
        sendBonus(player, 50, "Prayer: ", bonuses[12], "");
        sendBonus(player, 51, "Magic Damage: ", bonuses[13], "%");
        player.getSettings().updateWeight();
        player.getPacketDispatch().sendString("Attack bonus", 667, 34);
    }

    private static void sendBonus(Player player, int child, String name, int value, String suffix) {
        player.getPacketDispatch().sendString(name + (value >= 0 ? "+" : "") + value + suffix, 667, child);
    }

    /**
     * Converts weight-reducing equipment to its worn variant.
     */
    private static Item toWornVariant(Item item) {
        int id;
        switch (item.getId()) {
            case Items.SPOTTED_CAPE_10069:
                id = Items.SPOTTED_CAPE_10073;
                break;
            case Items.SPOTTIER_CAPE_10071:
                id = Items.SPOTTIER_CAPE_10074;
                break;
            case Items.PENANCE_GLOVES_10553:
                id = Items.PENANCE_GLOVES_10554;
                break;
            case Items.AGILE_TOP_14936:
                id = Items.AGILE_TOP_14937;
                break;
            case Items.AGILE_LEGS_14938:
                id = Items.AGILE_LEGS_14939;
                break;
            case Items.BOOTS_OF_LIGHTNESS_88:
                id = Items.BOOTS_OF_LIGHTNESS_89;
                break;
            default:
                return item;
        }

        return new Item(id, item.getAmount(), item.getCharge());
    }

    /**
     * Converts weight-reducing equipment to its base variant.
     */
    public static Item toBaseVariant(Item item) {
        int id;
        switch (item.getId()) {
            case Items.SPOTTED_CAPE_10073:
                id = Items.SPOTTED_CAPE_10069;
                break;
            case Items.SPOTTIER_CAPE_10074:
                id = Items.SPOTTIER_CAPE_10071;
                break;
            case Items.PENANCE_GLOVES_10554:
                id = Items.PENANCE_GLOVES_10553;
                break;
            case Items.AGILE_TOP_14937:
                id = Items.AGILE_TOP_14936;
                break;
            case Items.AGILE_LEGS_14939:
                id = Items.AGILE_LEGS_14938;
                break;
            case Items.BOOTS_OF_LIGHTNESS_89:
                id = Items.BOOTS_OF_LIGHTNESS_88;
                break;
            default:
                return item;
        }

        return new Item(id, item.getAmount(), item.getCharge());
    }
}
