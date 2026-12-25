package com.example.worthgui;

import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/** Chat-based search: click "Search", type a word in chat, get a filtered menu. */
public final class WorthSearch implements Listener {

    private static final long TIMEOUT_TICKS = 20L * 30;

    private final WorthGUI plugin;
    private final Map<UUID, Long> pending = new ConcurrentHashMap<>();
    private final AtomicLong tokens = new AtomicLong();

    public WorthSearch(WorthGUI plugin) {
        this.plugin = plugin;
    }

    /** Bedrock players get a pop-up form; everyone else types in chat. */
    public void begin(Player player) {
        if (Bukkit.getPluginManager().isPluginEnabled("floodgate") && BedrockSearchForm.isBedrock(player)) {
            pending.remove(player.getUniqueId());
            BedrockSearchForm.show(plugin, player);
            return;
        }
        beginChat(player);
    }

    /** Asks the player to type a search term in chat. */
    void beginChat(Player player) {
        long token = tokens.incrementAndGet();
        pending.put(player.getUniqueId(), token);
        player.sendMessage(Component.text(
                "Type what you want to search for in chat (or type 'cancel'). You have 30 seconds.",
                NamedTextColor.YELLOW));

        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (pending.remove(player.getUniqueId(), token) && player.isOnline()) {
                player.sendMessage(Component.text("Search timed out.", NamedTextColor.RED));
            }
        }, TIMEOUT_TICKS);
    }

    /** Opens the menu filtered by the query (or the full menu with a message if nothing matches). */
    public void openResults(Player player, String query) {
        String q = query.trim();
        List<WorthManager.Entry> all = plugin.worth().getEntries();
        if (q.isEmpty() || q.equalsIgnoreCase("cancel")) {
            if (!all.isEmpty()) new CategoryMenu(plugin).open(player);
            return;
        }

        List<WorthManager.Entry> results = all.stream().filter(e -> matches(e, q)).toList();
        if (results.isEmpty()) {
            player.sendMessage(Component.text("No items found for \"" + q + "\".", NamedTextColor.RED));
            if (!all.isEmpty()) new CategoryMenu(plugin).open(player);
            return;
        }
        new WorthMenu(plugin, results, 0, q).open(player);
    }

    static boolean matches(WorthManager.Entry entry, String query) {
        String q = query.toLowerCase(Locale.ROOT).trim();
        if (q.isEmpty()) return true;

        String text = entry.search();
        // "acaciaboat", "acacia_boat" and "acacia boat" all match
        String compactQuery = q.replace(" ", "").replace("_", "");
        if (text.replace(" ", "").contains(compactQuery)) return true;

        // word order doesn't matter: "planks oak"
        for (String word : q.split("[\\s_]+")) {
            if (!word.isEmpty() && !text.contains(word)) return false;
        }
        return true;
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onChat(AsyncChatEvent event) {
        Player player = event.getPlayer();
        if (pending.remove(player.getUniqueId()) == null) return;

        event.setCancelled(true); // don't broadcast the search term
        String text = PlainTextComponentSerializer.plainText().serialize(event.message()).trim();
        Bukkit.getScheduler().runTask(plugin, () -> {
            if (!player.isOnline()) return;
            if (text.equalsIgnoreCase("cancel")) {
                player.sendMessage(Component.text("Search cancelled.", NamedTextColor.GRAY));
            }
            openResults(player, text);
        });
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        pending.remove(event.getPlayer().getUniqueId());
    }
}
