import org.openrs2.deob.annotation.OriginalMember;

public class MiniMenu {

	@OriginalMember(owner = "client!qh", name = "c", descriptor = "I")
	public static int gregorianDateSeed;

	@OriginalMember(owner = "client!dp", name = "a", descriptor = "Lclient!nk;")
	public static Component pressedInventoryComponent;

	@OriginalMember(owner = "client!gg", name = "N", descriptor = "I")
	public static int anInt2293 = 0;

	public static Class2_Sub5 getShiftDropEntry() {
		return findShiftDropEntry(Static129.aClass135_19,
				Static148.shiftClickMod && Keyboard.instance != null && Keyboard.instance.isPressed(81)
						&& !Static330.aBoolean419 && !Static375.aBoolean477);
	}

	static Class2_Sub5 findShiftDropEntry(LinkedList entries, boolean enabled) {
		Node sentinel = entries.aClass2_130;
		if (!enabled || sentinel.prev == sentinel) {
			return null;
		}
		Class2_Sub5 defaultEntry = (Class2_Sub5) sentinel.prev;
		if (defaultEntry.anInt1008 < 0 || !isItemOperationOrUse(defaultEntry)) {
			return null;
		}
		Class2_Sub5 destroy = null;
		for (Node node = sentinel.prev; node != sentinel; node = node.prev) {
			Class2_Sub5 entry = (Class2_Sub5) node;
			if (entry.anInt1008 != defaultEntry.anInt1008 || entry.anInt1006 != defaultEntry.anInt1006
					|| entry.anInt1009 != defaultEntry.anInt1009 || !isItemOperation(entry) || entry.aString10 == null) {
				continue;
			}
			String option = entry.aString10.trim();
			if (option.equalsIgnoreCase("Drop") || option.equalsIgnoreCase(Static239.aClass79_95.getLocalized(client.language))) {
				return entry;
			}
			if (destroy == null && (option.equalsIgnoreCase("Destroy") || option.equalsIgnoreCase("Zerstören")
					|| option.equalsIgnoreCase("Détruire") || option.equalsIgnoreCase("Destruir"))) {
				destroy = entry;
			}
		}
		return destroy;
	}

	private static int actionCode(Class2_Sub5 entry) {
		return entry.anInt1005 >= 2000 ? entry.anInt1005 - 2000 : entry.anInt1005;
	}

	private static boolean isItemOperation(Class2_Sub5 entry) {
		int action = actionCode(entry);
		return action == 45 || action == 1011;
	}

	private static boolean isItemOperationOrUse(Class2_Sub5 entry) {
		return isItemOperation(entry) || actionCode(entry) == 49;
	}

	public static Class2_Sub5 getDefaultEntry() {
		Class2_Sub5 shiftDrop = getShiftDropEntry();
		if (shiftDrop != null) {
			return shiftDrop;
		}
		Node sentinel = Static129.aClass135_19.aClass2_130;
		return sentinel.prev == sentinel ? null : (Class2_Sub5) sentinel.prev;
	}

}
