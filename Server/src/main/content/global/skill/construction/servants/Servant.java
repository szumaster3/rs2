package content.global.skill.construction.servants;

import com.google.gson.JsonObject;
import core.game.node.entity.npc.NPC;
import core.game.node.item.Item;

import java.nio.ByteBuffer;

/**
 * @author Emperor
 */
public final class Servant extends NPC {

    private final ServantType type;
    private Item item;
    private int uses;
    private boolean greet;

    public Servant(ServantType type) {
        super(type.getId());
        this.type = type;
    }

    /**
     * Parse servant from Gson JsonObject.
     */
    public static Servant parse(JsonObject data) {
        int typeIndex = data.get("type").getAsInt();
        Servant servant = new Servant(ServantType.values()[typeIndex]);
        servant.uses = data.get("uses").getAsInt();

        if (data.has("item") && !data.get("item").isJsonNull()) {
            JsonObject itemObj = data.getAsJsonObject("item");
            int id = itemObj.get("id").getAsInt();
            int amount = itemObj.get("amount").getAsInt();
            servant.item = new Item(id, amount);
        }

        servant.greet = data.get("greet").getAsBoolean();

        return servant;
    }

    public Item getItem() {
        return item;
    }

    public void setItem(Item item) {
        this.item = item;
    }

    public int getUses() {
        return uses;
    }

    public void setUses(int uses) {
        this.uses = uses;
    }

    public boolean isGreet() {
        return greet;
    }

    public void setGreet(boolean greet) {
        this.greet = greet;
    }

    public ServantType getType() {
        return type;
    }
}
