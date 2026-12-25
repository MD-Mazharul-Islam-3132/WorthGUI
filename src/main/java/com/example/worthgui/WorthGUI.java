package com.example.worthgui;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.OptionalDouble;
import java.util.Set;
import java.util.TreeSet;

public final class WorthGUI extends JavaPlugin {

    private WorthManager worth;
    private WorthSearch search;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        worth = new WorthManager(this);
        search = new WorthSearch(this);
        getServer().getPluginManager().registerEvents(new WorthMenuListener(this), this);
        getServer().getPluginManager().registerEvents(search, this);
        getServer().getPluginManager().registerEvents(new CategoryMenu.Clicks(), this);

        // Registered on the first tick, i.e. after every plugin has enabled, so /worth is ours
        // even if EssentialsX owns the command, while security plugins still get to run first.
        getServer().getScheduler().runTask(this, () ->
                getServer().getPluginManager().registerEvents(new WorthCommandInterceptor(this), this));
    }

    @Override
    public void onDisable() {
        // Close any open worth menu so players are never left in a menu that no longer has its click protection
        for (Player player : getServer().getOnlinePlayers()) {
            if (WorthMenu.of(player.getOpenInventory().getTopInventory()) != null
                    || CategoryMenu.isMenu(player.getOpenInventory().getTopInventory())) {
                player.closeInventory();
            }
        }
    }

    public WorthManager worth() { return worth; }

    public WorthSearch search() { return search; }

    public String menuTitle() {
        return getConfig().getString("title", "Item Worth");
    }

    public String formatPrice(double price) {
        return getConfig().getString("currency-symbol", "$") + String.format(Locale.US, "%,.2f", price);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        handleWorth(sender, args);
        return true;
    }

    /** Shared by the registered command and the /worth interceptor. */
    public void handleWorth(CommandSender sender, String[] args) {
        if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {
            if (!sender.hasPermission("worthgui.reload")) {
                sender.sendMessage(Component.text("You don't have permission.", NamedTextColor.RED));
                return;
            }
            reloadConfig();
            worth.forceReload();
            sender.sendMessage(Component.text("WorthGUI reloaded.", NamedTextColor.GREEN));
            return;
        }

        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can use this command.");
            return;
        }
        if (!player.hasPermission("worthgui.use")) {
            player.sendMessage(Component.text("You don't have permission.", NamedTextColor.RED));
            return;
        }

        if (args.length >= 1 && args[0].equalsIgnoreCase("search")) {
            if (args.length == 1) {
                search.begin(player);
            } else {
                search.openResults(player, String.join(" ", java.util.Arrays.copyOfRange(args, 1, args.length)));
            }
            return;
        }

        if (args.length >= 1) {
            showPrice(player, args[0]);
            return;
        }

        List<WorthManager.Entry> entries = worth.getEntries();
        if (entries.isEmpty()) {
            player.sendMessage(Component.text(
                    "No worth data found. Is EssentialsX installed with a worth.yml?", NamedTextColor.RED));
            return;
        }
        new CategoryMenu(this).open(player);
    }

    private void showPrice(Player player, String arg) {
        ItemStack stack;
        int amount = 1;
        if (arg.equalsIgnoreCase("hand")) {
            ItemStack held = player.getInventory().getItemInMainHand();
            if (held.getType().isAir()) {
                player.sendMessage(Component.text("You aren't holding anything.", NamedTextColor.RED));
                return;
            }
            amount = held.getAmount();
            stack = held.clone();
            stack.setAmount(1);
        } else {
            Material material = worth.findMaterial(arg);
            if (material == null) {
                WorthManager.Entry custom = worth.findCustom(arg);
                if (custom == null) {
                    player.sendMessage(Component.text("Unknown item: " + arg, NamedTextColor.RED));
                } else {
                    player.sendMessage(Component.text(
                            custom.label() + " is worth " + formatPrice(custom.price()) + ".", NamedTextColor.GREEN));
                }
                return;
            }
            stack = new ItemStack(material);
        }

        OptionalDouble price = worth.getPrice(stack);
        String name = stack.getType().name().toLowerCase(Locale.ROOT).replace('_', ' ');
        if (price.isEmpty()) {
            player.sendMessage(Component.text(name + " can't be sold.", NamedTextColor.RED));
            return;
        }
        String msg = name + " is worth " + formatPrice(price.getAsDouble()) + " each";
        if (amount > 1) msg += " (" + formatPrice(price.getAsDouble() * amount) + " for " + amount + ")";
        player.sendMessage(Component.text(msg + ".", NamedTextColor.GREEN));
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length != 1) return List.of();
        String prefix = args[0].toLowerCase(Locale.ROOT);
        List<String> out = new ArrayList<>();
        if ("hand".startsWith(prefix)) out.add("hand");
        if ("search".startsWith(prefix)) out.add("search");
        if ("reload".startsWith(prefix) && sender.hasPermission("worthgui.reload")) out.add("reload");
        Set<String> names = new TreeSet<>();
        for (WorthManager.Entry e : worth.getEntries()) {
            if (e.label() == null) names.add(e.item().getType().name().toLowerCase(Locale.ROOT));
        }
        names.addAll(worth.customKeys());
        for (String n : names) {
            if (n.startsWith(prefix)) out.add(n);
            if (out.size() >= 50) break;
        }
        return out;
    }
}
