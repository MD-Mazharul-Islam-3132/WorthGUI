package com.example.worthgui;

import org.bukkit.Bukkit;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;

public final class WorthMenuListener implements Listener {

    private final WorthGUI plugin;

    public WorthMenuListener(WorthGUI plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        WorthMenu menu = WorthMenu.of(event.getView().getTopInventory());
        if (menu == null) return;
        event.setCancelled(true); // also blocks shift-click / hotkey tricks from the player's inventory

        if (!(event.getWhoClicked() instanceof Player player)) return;
        if (event.getClickedInventory() != event.getView().getTopInventory()) return;

        switch (event.getRawSlot()) {
            case WorthMenu.PREV -> {
                if (menu.page() > 0) later(player, menu, () -> menu.withPage(menu.page() - 1).open(player));
            }
            case WorthMenu.NEXT -> {
                if (menu.page() < menu.maxPage()) later(player, menu, () -> menu.withPage(menu.page() + 1).open(player));
            }
            case WorthMenu.CATEGORIES -> later(player, menu, () -> new CategoryMenu(plugin).open(player));
            case WorthMenu.CLOSE -> later(player, menu, player::closeInventory);
            case WorthMenu.SEARCH -> later(player, menu, () -> {
                player.closeInventory();
                plugin.search().begin(player);
            });
            case WorthMenu.CLEAR -> {
                if (menu.query() != null) {
                    later(player, menu, () -> new CategoryMenu(plugin).open(player));
                }
            }
            default -> { }
        }
    }

    @EventHandler
    public void onDrag(InventoryDragEvent event) {
        if (WorthMenu.of(event.getView().getTopInventory()) != null) {
            event.setCancelled(true);
        }
    }

    /** Opening/closing inventories is done on the next tick, not inside the click event. */
    private void later(Player player, WorthMenu menu, Runnable action) {
        player.playSound(Sound.sound(Key.key("ui.button.click"), Sound.Source.UI, 0.6f, 1.0f));
        Bukkit.getScheduler().runTask(plugin, () -> {
            // only act if the player is still looking at this exact menu
            if (player.isOnline() && WorthMenu.of(player.getOpenInventory().getTopInventory()) == menu) {
                action.run();
            }
        });
    }
}
