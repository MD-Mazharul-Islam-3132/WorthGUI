package com.example.worthgui;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

public final class WorthMenu implements InventoryHolder {

    static final int PAGE_SIZE = 45;                    // slots 0-44: items
    // slots 45-53: controls
    static final int PREV = 45, SEARCH = 47, CLOSE = 49, CLEAR = 51, NEXT = 53;
    static final int CATEGORIES = 46;

    private final WorthGUI plugin;
    private final List<WorthManager.Entry> entries;
    private final String query; // null = not searching
    private final int page;
    private final int maxPage;
    private final Category category; // null = all items
    private final Inventory inventory;

    public WorthMenu(WorthGUI plugin, List<WorthManager.Entry> entries, int page, String query) {
        this(plugin, entries, page, query, null);
    }

    WorthMenu(WorthGUI plugin, List<WorthManager.Entry> entries, int page, String query, Category category) {
        this.category = category;
        this.plugin = plugin;
        this.entries = entries;
        this.query = query;
        this.maxPage = Math.max(0, (entries.size() - 1) / PAGE_SIZE);
        this.page = Math.min(Math.max(page, 0), maxPage);

        String base = query == null ? (category == null ? plugin.menuTitle() : category.title) : "Search: " + shorten(query, 16);
        this.inventory = Bukkit.createInventory(this, 54,
                Component.text(base + " (" + (this.page + 1) + "/" + (maxPage + 1) + ")",
                        NamedTextColor.DARK_GREEN));
        build();
    }

    private static String shorten(String text, int max) {
        return text.length() <= max ? text : text.substring(0, max - 1) + "…";
    }

    private void build() {
        int start = page * PAGE_SIZE;
        for (int i = 0; i < PAGE_SIZE && start + i < entries.size(); i++) {
            inventory.setItem(i, priceItem(entries.get(start + i)));
        }

        ItemStack filler = button(Material.GRAY_STAINED_GLASS_PANE, Component.text(" "));
        for (int s = 45; s < 54; s++) inventory.setItem(s, filler);

        if (page > 0)
            inventory.setItem(PREV, button(Material.ARROW, Component.text("Previous Page", NamedTextColor.YELLOW)));

        inventory.setItem(CATEGORIES, button(Material.BOOKSHELF,
                Component.text("Categories", NamedTextColor.LIGHT_PURPLE)));

        ItemStack search = button(Material.PAPER, Component.text("Search", NamedTextColor.AQUA));
        ItemMeta searchMeta = search.getItemMeta();
        List<Component> searchLore = new ArrayList<>();
        searchLore.add(note("Click, then type in chat"));
        if (query != null) searchLore.add(note("Current search: " + query));
        searchMeta.lore(searchLore);
        search.setItemMeta(searchMeta);
        inventory.setItem(SEARCH, search);

        inventory.setItem(CLOSE, button(Material.BARRIER, Component.text("Close", NamedTextColor.RED)));

        if (query != null)
            inventory.setItem(CLEAR, button(Material.HOPPER, Component.text("Clear Search", NamedTextColor.GOLD)));

        if (page < maxPage)
            inventory.setItem(NEXT, button(Material.ARROW, Component.text("Next Page", NamedTextColor.YELLOW)));
    }

    private ItemStack priceItem(WorthManager.Entry entry) {
        ItemStack item = entry.item().clone();
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            List<Component> lore = new ArrayList<>();
            lore.add(Component.text("Sell price: ", NamedTextColor.GRAY)
                    .append(Component.text(plugin.formatPrice(entry.price()), NamedTextColor.GREEN))
                    .decoration(TextDecoration.ITALIC, false));
            Material type = item.getType();
            if (type == Material.ENCHANTED_BOOK) {
                lore.add(note("Same price for any enchantment"));
            } else if (type == Material.TIPPED_ARROW) {
                lore.add(note("Same price for any effect"));
            }
            meta.lore(lore);
            item.setItemMeta(meta);
        }
        return item;
    }

    private static Component note(String text) {
        return Component.text(text, NamedTextColor.DARK_GRAY).decoration(TextDecoration.ITALIC, false);
    }

    private static ItemStack button(Material material, Component name) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(name.decoration(TextDecoration.ITALIC, false));
        item.setItemMeta(meta);
        return item;
    }

    /**
     * The WorthMenu shown in this inventory, or null. Checking the location first keeps this cheap:
     * real chests have a location, and calling getHolder() on them builds a block-state snapshot.
     */
    static WorthMenu of(Inventory top) {
        if (top == null || top.getLocation() != null) return null;
        return top.getHolder() instanceof WorthMenu menu ? menu : null;
    }

    public void open(Player player) { player.openInventory(inventory); }

    public WorthMenu withPage(int newPage) { return new WorthMenu(plugin, entries, newPage, query, category); }

    public int page() { return page; }
    public int maxPage() { return maxPage; }
    public String query() { return query; }

    @Override
    public Inventory getInventory() { return inventory; }
}
