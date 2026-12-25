package com.example.worthgui;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;

import java.util.Arrays;

/**
 * Catches "/worth" before the server dispatches it, so this plugin's menu opens even if
 * EssentialsX registered the command first. Registered after all plugins have enabled so
 * that security plugins (e.g. AuthMe) can cancel the command before we see it.
 */
public final class WorthCommandInterceptor implements Listener {

    private final WorthGUI plugin;

    public WorthCommandInterceptor(WorthGUI plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onCommand(PlayerCommandPreprocessEvent event) {
        String message = event.getMessage().trim();
        if (!message.startsWith("/")) return;

        String[] parts = message.substring(1).trim().split("\\s+");
        if (!parts[0].equalsIgnoreCase("worth")) return;

        event.setCancelled(true);
        plugin.handleWorth(event.getPlayer(), Arrays.copyOfRange(parts, 1, parts.length));
    }
}
