package com.example.worthgui;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** The "Categories" screen. */
public final class CategoryMenu implements InventoryHolder {

    private static final int[] SLOTS = {11, 12, 13, 14, 15, 20, 21, 22, 23, 24, 31};
    private static final int SEARCH = 39, CLOSE = 41;

    private final WorthGUI plugin;
    private final Inventory inventory;
    private final Map<Integer, Category> buttons = new HashMap<>();

    CategoryMenu(WorthGUI plugin) {
        this.plugin = plugin;
        this.inventory = Bukkit.createInventory(this, 45,
                Component.text("Categories", NamedTextColor.DARK_GREEN));

        ItemStack filler = button(Material.GRAY_STAINED_GLASS_PANE, " ", NamedTextColor.GRAY, null);
        for (int s = 0; s < 45; s++) inventory.setItem(s, filler);

        int next = 0;
        for (Category category : Category.values()) {
            int count = entries(plugin, category).size();
            if (count == 0) continue; // hide categories with nothing to sell
            int slot = SLOTS[next++];
            buttons.put(slot, category);
            Material icon = Material.matchMaterial(category.icon);
            inventory.setItem(slot, button(icon == null ? Material.CHEST : icon,
                    category.title, NamedTextColor.AQUA, count + " items"));
        }
        inventory.setItem(SEARCH, button(Material.PAPER, "Search", NamedTextColor.AQUA, "Find any item by name"));
        inventory.setItem(CLOSE, button(Material.BARRIER, "Close", NamedTextColor.RED, null));
    }

    private static String id(WorthManager.Entry entry) {
        return entry.item().getType().name().toLowerCase(Locale.ROOT);
    }

    /** The price list filtered to one category and sorted like the creative menu. */
    static List<WorthManager.Entry> entries(WorthGUI plugin, Category category) {
        Comparator<String> order = category.order();
        return plugin.worth().getEntries().stream()
                .filter(e -> Category.of(id(e)) == category)
                .sorted((a, b) -> order.compare(id(a), id(b)))
                .toList();
    }

    private static ItemStack button(Material material, String name, NamedTextColor color, String note) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(Component.text(name, color).decoration(TextDecoration.ITALIC, false));
        if (note != null) {
            meta.lore(List.of(Component.text(note, NamedTextColor.DARK_GRAY)
                    .decoration(TextDecoration.ITALIC, false)));
        }
        meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES);
        item.setItemMeta(meta);
        return item;
    }

    void open(Player player) { player.openInventory(inventory); }

    static boolean isMenu(Inventory top) {
        return top != null && top.getLocation() == null && top.getHolder() instanceof CategoryMenu;
    }

    @Override
    public Inventory getInventory() { return inventory; }

    public static final class Clicks implements Listener {

        @EventHandler
        public void onClick(InventoryClickEvent event) {
            Inventory top = event.getView().getTopInventory();
            if (!isMenu(top)) return;
            event.setCancelled(true);

            if (!(event.getWhoClicked() instanceof Player player)) return;
            if (event.getClickedInventory() != top) return;

            CategoryMenu menu = (CategoryMenu) top.getHolder();
            Category category = menu.buttons.get(event.getRawSlot());
            int slot = event.getRawSlot();
            if (category == null && slot != SEARCH && slot != CLOSE) return;

            player.playSound(Sound.sound(Key.key("ui.button.click"), Sound.Source.UI, 0.6f, 1.0f));
            Bukkit.getScheduler().runTask(menu.plugin, () -> {
                if (!player.isOnline() || player.getOpenInventory().getTopInventory().getHolder() != menu) return;
                WorthGUI plugin = menu.plugin;
                if (slot == CLOSE) {
                    player.closeInventory();
                } else if (slot == SEARCH) {
                    player.closeInventory();
                    plugin.search().begin(player);
                } else {
                    new WorthMenu(plugin, entries(plugin, category), 0, null, category).open(player);
                }
            });
        }

        @EventHandler
        public void onDrag(InventoryDragEvent event) {
            if (isMenu(event.getView().getTopInventory())) event.setCancelled(true);
        }
    }
}
