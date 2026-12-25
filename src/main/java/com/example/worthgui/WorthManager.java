package com.example.worthgui;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class WorthManager {

    /** label is non-null only for "custom" entries (explorer maps) that have no Material of their own. */
    public record Entry(ItemStack item, double price, String label, String search) {}

    // e.g. potion{potion:fireresistance}
    private static final Pattern VARIANT = Pattern.compile("^([a-z0-9_]+)\\{potion:([a-z0-9_]+)\\}$");

    /** Typos / alternate names found in worth.yml potion variants. */
    private static final Map<String, String> POTION_ALIASES = Map.of(
            "breathing", "waterbreathing");

    /** Names used by worth.yml that differ from the item names on this server (same item, same price). */
    private static final Map<String, String> ALIASES = Map.ofEntries(
            Map.entry("azalealeavesflowers", "floweringazalealeaves"),
            Map.entry("dryshortgrass", "shortdrygrass"),
            Map.entry("drytallgrass", "talldrygrass"),
            Map.entry("endstoneslab", "endstonebrickslab"),
            Map.entry("endstonestairs", "endstonebrickstairs"),
            Map.entry("endstonewall", "endstonebrickwall"),
            Map.entry("grass", "shortgrass"),
            Map.entry("web", "cobweb"),
            Map.entry("scute", "turtlescute"),
            Map.entry("powderedsnowbucket", "powdersnowbucket"),
            Map.entry("melonblock", "melon"),
            Map.entry("skeletonbannerpattern", "skullbannerpattern"),
            Map.entry("snoutbannerpattern", "piglinbannerpattern"));

    /** Display names for explorer-map entries (all shown as a filled map). */
    private static final Map<String, String> MAP_NAMES = Map.ofEntries(
            Map.entry("abandonedcampmap", "Abandoned Camp Map"),
            Map.entry("buriedancientcitymap", "Ancient City Map"),
            Map.entry("buriedmineshaftmap", "Mineshaft Map"),
            Map.entry("buriedtreasuremap", "Buried Treasure Map"),
            Map.entry("buriedtrialchambersmap", "Trial Chambers Map"),
            Map.entry("desertpyramidmap", "Desert Pyramid Map"),
            Map.entry("desertvillagemap", "Desert Village Map"),
            Map.entry("junglepyramidmap", "Jungle Temple Map"),
            Map.entry("oceanmonumentmap", "Ocean Monument Map"),
            Map.entry("plainsvillagemap", "Plains Village Map"),
            Map.entry("savannavillagemap", "Savanna Village Map"),
            Map.entry("snowyvillagemap", "Snowy Village Map"),
            Map.entry("swamphutmap", "Swamp Hut Map"),
            Map.entry("taigavillagemap", "Taiga Village Map"),
            Map.entry("warmoceanruinsmap", "Warm Ocean Ruins Map"),
            Map.entry("woodlandmansionmap", "Woodland Mansion Map"));

    private final JavaPlugin plugin;
    private final File file;
    private final PotionSupport potionSupport;
    private final Map<String, Material> materials = new HashMap<>();

    private long lastModified = -1;
    private Map<String, Double> prices = Map.of();
    private Map<String, Entry> customs = Map.of();
    private List<Entry> entries = List.of();

    public WorthManager(JavaPlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder().getParentFile(), "Essentials/worth.yml");
        this.potionSupport = new PotionSupport(plugin.getLogger());

        // EssentialsX names have no underscores (acaciaboat), so index by name without them
        for (Material m : Material.values()) {
            if (m.isLegacy() || !m.isItem() || m.isAir()) continue;
            materials.put(norm(m.name()), m);
        }
    }

    static String norm(String s) {
        String n = s.toLowerCase(Locale.ROOT);
        if (n.startsWith("minecraft:")) n = n.substring("minecraft:".length());
        return n.replace("_", "");
    }

    /** Lowercase words describing an item, used by the menu search. */
    private String searchText(ItemStack stack) {
        String text = stack.getType().name().toLowerCase(Locale.ROOT).replace('_', ' ');
        String potion = potionSupport.typeWords(stack);
        return potion == null ? text : text + " " + potion;
    }

    /** Unique key for an item: material, plus potion type for potions. */
    private String variantKey(ItemStack stack) {
        String key = norm(stack.getType().name());
        String potion = potionSupport.typeKey(stack);
        return potion == null ? key : key + "{potion:" + potion + "}";
    }

    /** Finds the real item for a worth.yml name that has no direct match, or null. */
    private Material resolveAlias(String name) {
        String alias = ALIASES.get(name);
        if (alias != null) return materials.get(alias);
        // blackdyedcandle -> blackcandle (also bundle, shulkerbox, terracotta)
        if (name.contains("dyed")) {
            Material m = materials.get(name.replace("dyed", ""));
            if (m != null) return m;
        }
        // exposedcopperblock -> exposedcopper (weathered/oxidized/waxed too)
        if (name.endsWith("copperblock")) {
            return materials.get(name.substring(0, name.length() - "block".length()));
        }
        return null;
    }

    public Material findMaterial(String name) {
        return materials.get(norm(name));
    }

    /** Custom (non-Material) entry such as an explorer map, or null. */
    public synchronized Entry findCustom(String name) {
        getEntries();
        return customs.get(norm(name));
    }

    public synchronized Set<String> customKeys() {
        getEntries();
        return customs.keySet();
    }

    /** Returns cached entries, reloading if worth.yml changed on disk. */
    public synchronized List<Entry> getEntries() {
        if (!file.isFile()) {
            lastModified = -1;
            prices = Map.of();
            customs = Map.of();
            return entries = List.of();
        }
        if (file.lastModified() != lastModified) load();
        return entries;
    }

    public synchronized OptionalDouble getPrice(ItemStack stack) {
        getEntries();
        Double p = prices.get(variantKey(stack));
        if (p == null) p = prices.get(norm(stack.getType().name())); // fall back to plain material
        return p == null ? OptionalDouble.empty() : OptionalDouble.of(p);
    }

    public synchronized void forceReload() {
        lastModified = -1;
        getEntries();
    }

    private void load() {
        lastModified = file.lastModified();
        ConfigurationSection section = YamlConfiguration.loadConfiguration(file)
                .getConfigurationSection("worth");
        Map<String, Double> map = new HashMap<>();
        Map<String, Entry> list = new HashMap<>();
        Map<String, Entry> customMap = new HashMap<>();
        List<String> skipped = new ArrayList<>();
        Map<String, Double> aliasPrices = new HashMap<>();
        Map<String, Entry> aliasEntries = new HashMap<>();

        if (section != null) {
            for (String rawKey : section.getKeys(false)) {
                // Numbers only; legacy data-value sub-sections are skipped
                if (!(section.get(rawKey) instanceof Number n)) {
                    skipped.add(rawKey + "  (not a plain number)");
                    continue;
                }
                double price = n.doubleValue();
                if (price <= 0) {
                    skipped.add(rawKey + "  (price is 0 or less)");
                    continue;
                }

                String key = rawKey.toLowerCase(Locale.ROOT);
                String base = key;
                Object type = null;
                Matcher mt = VARIANT.matcher(key);
                if (mt.matches()) {
                    base = mt.group(1);
                    String t = norm(mt.group(2));
                    type = potionSupport.find(POTION_ALIASES.getOrDefault(t, t));
                    if (type == null) {
                        skipped.add(rawKey + "  (unknown or unsupported potion type)");
                        continue;
                    }
                }

                Material m = materials.get(norm(base));
                if (m == null) {
                    Material alias = type == null ? resolveAlias(norm(base)) : null;
                    if (alias != null) {
                        ItemStack aliasItem = new ItemStack(alias);
                        String avk = variantKey(aliasItem);
                        aliasPrices.putIfAbsent(avk, price);
                        aliasEntries.putIfAbsent(avk, new Entry(aliasItem, price, null, searchText(aliasItem)));
                        continue;
                    }
                    // Explorer maps etc. have no Material: show them as a named filled map
                    if (type == null && key.endsWith("map")) {
                        Entry custom = customMapEntry(key, price);
                        String ck = norm(key);
                        list.put(ck, custom);
                        customMap.put(ck, custom);
                        map.put(ck, price);
                    } else {
                        skipped.add(rawKey + "  (no matching item)");
                    }
                    continue;
                }

                ItemStack item = new ItemStack(m);
                if (type != null) {
                    potionSupport.apply(item, type);
                } else if (m == Material.POTION || m == Material.SPLASH_POTION || m == Material.LINGERING_POTION) {
                    potionSupport.applyWater(item); // plain potions show as water bottles
                }

                String vk = variantKey(item);
                map.put(vk, price);
                list.put(vk, new Entry(item, price, null, searchText(item)));
            }
        }

        // alias entries never override a name that matched an item directly
        aliasPrices.forEach(map::putIfAbsent);
        aliasEntries.forEach(list::putIfAbsent);

        writeSkippedReport(skipped);

        prices = Map.copyOf(map);
        customs = Map.copyOf(customMap);
        entries = list.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(Map.Entry::getValue)
                .toList();
    }

    private static Entry customMapEntry(String key, double price) {
        String label = MAP_NAMES.getOrDefault(key, Character.toUpperCase(key.charAt(0)) + key.substring(1));
        ItemStack item = new ItemStack(Material.FILLED_MAP);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(Component.text(label, NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false));
            item.setItemMeta(meta);
        }
        return new Entry(item, price, label, label.toLowerCase(Locale.ROOT));
    }

    private void writeSkippedReport(List<String> skipped) {
        File report = new File(plugin.getDataFolder(), "skipped.txt");
        try {
            plugin.getDataFolder().mkdirs();
            Files.write(report.toPath(), skipped);
        } catch (IOException ignored) {
        }
        if (!skipped.isEmpty()) {
            plugin.getLogger().info(skipped.size() + " worth.yml entries were not shown (no matching item). "
                    + "See plugins/WorthGUI/skipped.txt");
        }
    }
}
