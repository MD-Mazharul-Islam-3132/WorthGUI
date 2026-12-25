package com.example.worthgui;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.geysermc.cumulus.form.CustomForm;
import org.geysermc.floodgate.api.FloodgateApi;

/**
 * Search pop-up for Bedrock players. This is the only class that uses Floodgate,
 * so only call it after checking that the Floodgate plugin is enabled.
 */
final class BedrockSearchForm {

    // time for the previous screen to close before the next one opens
    private static final long SCREEN_DELAY_TICKS = 10L;

    private BedrockSearchForm() { }

    static boolean isBedrock(Player player) {
        return FloodgateApi.getInstance().isFloodgatePlayer(player.getUniqueId());
    }

    static void show(WorthGUI plugin, Player player) {
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (!player.isOnline()) return;

            boolean sent = FloodgateApi.getInstance().sendForm(player.getUniqueId(), CustomForm.builder()
                    .title("Search Items")
                    .input("Item name", "e.g. iron")
                    .validResultHandler(response -> {
                        String text = response.asInput(0);
                        // the answer arrives off the main thread, so go back to it before opening a menu
                        Bukkit.getScheduler().runTaskLater(plugin, () -> {
                            if (player.isOnline()) {
                                plugin.search().openResults(player, text == null ? "" : text);
                            }
                        }, SCREEN_DELAY_TICKS);
                    }));

            if (!sent) plugin.search().beginChat(player); // fall back to chat search
        }, SCREEN_DELAY_TICKS);
    }
}
