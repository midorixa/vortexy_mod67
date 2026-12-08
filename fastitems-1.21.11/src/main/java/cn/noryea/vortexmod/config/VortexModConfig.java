package cn.noryea.vortexmod.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Config in {@code config/vortex_mod.json}. The four boolean keys are the same as in the old
 * MidnightLib config, so existing settings are picked up automatically.
 */
public final class VortexModConfig {
    public static final float MIN_SCALE = 0.10F;
    public static final float MAX_SCALE = 4.00F;
    /** Size given to an item when it is added to the individual size list. */
    public static final float DEFAULT_ITEM_SCALE = 0.50F;

    private static final Logger LOGGER = LoggerFactory.getLogger("VortexMod");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static VortexModConfig instance = new VortexModConfig();

    public boolean enable = true;
    public boolean castShadows = true;
    public boolean renderSidesOfItems = false;
    public boolean affect3DModels = true;

    /** Size of every dropped item that has no individual size. 1.0 = vanilla. */
    public float globalScale = 1.0F;
    /** Individual sizes by item id (e.g. "minecraft:cobblestone"). Overrides {@link #globalScale}. */
    public Map<String, Float> itemScales = new LinkedHashMap<>();

    /** Item -> individual size, or NaN when the item has none. */
    private final transient Map<Item, Float> overrideCache = new IdentityHashMap<>();

    public static VortexModConfig get() {
        return instance;
    }

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("vortex_mod.json");
    }

    public static void load() {
        Path file = file();
        if (!Files.exists(file)) {
            save();
            return;
        }
        try (Reader reader = Files.newBufferedReader(file)) {
            VortexModConfig loaded = GSON.fromJson(reader, VortexModConfig.class);
            if (loaded != null) {
                loaded.sanitize();
                instance = loaded;
            }
        } catch (IOException | RuntimeException e) {
            LOGGER.warn("Could not read {}, using defaults", file, e);
        }
    }

    public static void save() {
        Path file = file();
        try {
            Files.createDirectories(file.getParent());
            try (Writer writer = Files.newBufferedWriter(file)) {
                GSON.toJson(instance, writer);
            }
        } catch (IOException e) {
            LOGGER.warn("Could not write {}", file, e);
        }
    }

    private void sanitize() {
        globalScale = clamp(globalScale);
        Map<String, Float> clean = new LinkedHashMap<>();
        if (itemScales != null) {
            for (Map.Entry<String, Float> entry : itemScales.entrySet()) {
                if (entry.getKey() != null && entry.getValue() != null && !entry.getValue().isNaN()) {
                    clean.put(entry.getKey(), clamp(entry.getValue()));
                }
            }
        }
        itemScales = clean;
        overrideCache.clear();
    }

    /** Final size for a dropped item of this type. */
    public float scaleFor(Item item) {
        if (itemScales.isEmpty()) {
            return globalScale;
        }
        Float cached = overrideCache.get(item);
        if (cached == null) {
            Float override = itemScales.get(Registries.ITEM.getId(item).toString());
            cached = override == null ? Float.NaN : override;
            overrideCache.put(item, cached);
        }
        return cached.isNaN() ? globalScale : cached;
    }

    public void setItemScale(String id, float scale) {
        itemScales.put(id, clamp(scale));
        overrideCache.clear();
    }

    public void removeItemScale(String id) {
        itemScales.remove(id);
        overrideCache.clear();
    }

    public static float clamp(float scale) {
        if (Float.isNaN(scale)) {
            return 1.0F;
        }
        return Math.max(MIN_SCALE, Math.min(MAX_SCALE, scale));
    }

    /** Rounds to 5 % steps. */
    public static float snap(float scale) {
        return clamp(Math.round(scale * 20.0F) / 20.0F);
    }
}
