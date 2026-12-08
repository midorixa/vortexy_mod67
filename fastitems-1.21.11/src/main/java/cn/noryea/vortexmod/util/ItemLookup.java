package cn.noryea.vortexmod.util;

import net.minecraft.item.Item;
import net.minecraft.registry.Registries;

import java.util.HashMap;
import java.util.Map;

/** Item id string -> Item. Built once, because the item registry does not change while the game runs. */
public final class ItemLookup {
    private static Map<String, Item> byId;

    private ItemLookup() {
    }

    /** Returns null for ids that do not exist (e.g. an item from a mod that was removed). */
    public static Item find(String id) {
        if (byId == null) {
            Map<String, Item> map = new HashMap<>();
            for (Item item : Registries.ITEM) {
                map.put(Registries.ITEM.getId(item).toString(), item);
            }
            byId = map;
        }
        return byId.get(id);
    }
}
