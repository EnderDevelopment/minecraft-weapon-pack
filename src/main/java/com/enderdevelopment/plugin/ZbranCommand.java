package com.enderdevelopment.plugin;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

public class ZbranCommand implements CommandExecutor, TabCompleter {

    private final Main plugin;
    @SuppressWarnings("unused")
    private final NamespacedKey weaponKey;

    public ZbranCommand(Main plugin, NamespacedKey weaponKey) {
        this.plugin = plugin;
        this.weaponKey = weaponKey;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("enderweapon.give")) {
            sender.sendMessage(Component.text("You do not have permission.").color(NamedTextColor.RED));
            return true;
        }
        if (args.length > 0) {
            Player target = plugin.getServer().getPlayerExact(args[0]);
            if (target == null) {
                sender.sendMessage(Component.text("Player not found: " + args[0]).color(NamedTextColor.RED));
                return true;
            }
            plugin.giveWeapon(target);
            sender.sendMessage(Component.text("Ender Blade given to " + target.getName() + ".")
                    .color(NamedTextColor.DARK_PURPLE));
            return true;
        }
        if (sender instanceof Player player) {
            plugin.giveWeapon(player);
            return true;
        }
        sender.sendMessage(Component.text("Usage: /zbran <player>").color(NamedTextColor.RED));
        return true;
    }

    @Override
    public java.util.List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            return plugin.getServer().getOnlinePlayers().stream()
                    .map(Player::getName)
                    .filter(name -> name.toLowerCase().startsWith(args[0].toLowerCase()))
                    .toList();
        }
        return java.util.List.of();
    }
}
