package com.example.worthgui;

import org.bukkit.Keyed;
import org.bukkit.Registry;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.PotionMeta;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Logger;

/**
 * Handles potion types through reflection. If the potion API ever changes, only potion variants
 * stop working (they are reported in skipped.txt); the plugin still compiles and runs.
 */
final class PotionSupport {

    private final Map<String, Object> types = new HashMap<>();
    private Method setBase;
    private Method getBase;
    private boolean ok;

    PotionSupport(Logger log) {
        try {
            Class<?> typeClass = Class.forName("org.bukkit.potion.PotionType");
            Object registry = Registry.class.getField("POTION").get(null);
            for (Object o : (Iterable<?>) registry) {
                types.put(WorthManager.norm(((Keyed) o).getKey().getKey()), o);
            }
            setBase = PotionMeta.class.getMethod("setBasePotionType", typeClass);
            getBase = PotionMeta.class.getMethod("getBasePotionType");
            ok = types.containsKey("water");
        } catch (Throwable t) {
            ok = false;
        }
        if (!ok) {
            log.warning("Potion API not available - potion variants will not be listed.");
        }
    }

    /** Potion type by name without underscores (e.g. "longfireresistance"), or null. */
    Object find(String normalizedName) {
        return ok ? types.get(normalizedName) : null;
    }

    void apply(ItemStack item, Object type) {
        if (!ok || type == null) return;
        if (item.getItemMeta() instanceof PotionMeta pm) {
            try {
                setBase.invoke(pm, type);
                item.setItemMeta(pm);
            } catch (ReflectiveOperationException ignored) {
            }
        }
    }

    void applyWater(ItemStack item) {
        apply(item, types.get("water"));
    }

    /** Raw potion type key of an item (e.g. "long_fire_resistance"), or null if none / plain water. */
    private String rawKey(ItemStack stack) {
        if (!ok || !(stack.getItemMeta() instanceof PotionMeta pm)) return null;
        try {
            Object t = getBase.invoke(pm);
            if (t == null) return null;
            String key = ((Keyed) t).getKey().getKey();
            return key.equals("water") ? null : key;
        } catch (ReflectiveOperationException e) {
            return null;
        }
    }

    /** Normalized potion type of an item (e.g. "longfireresistance"), or null. */
    String typeKey(ItemStack stack) {
        String raw = rawKey(stack);
        return raw == null ? null : WorthManager.norm(raw);
    }

    /** Potion type as words (e.g. "long fire resistance"), or null. Used for searching. */
    String typeWords(ItemStack stack) {
        String raw = rawKey(stack);
        return raw == null ? null : raw.replace('_', ' ');
    }
}
