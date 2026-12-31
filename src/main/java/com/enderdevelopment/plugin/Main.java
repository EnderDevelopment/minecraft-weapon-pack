package com.enderdevelopment.plugin;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;

public final class Main extends JavaPlugin {

    private NamespacedKey weaponKey;

    @Override
    public void onEnable() {
        this.weaponKey = new NamespacedKey(this, "ender_blade");
        Bukkit.getPluginManager().registerEvents(new WeaponListener(this, weaponKey), this);
        ZbranCommand cmd = new ZbranCommand(this, weaponKey);
        getCommand("zbran").setExecutor(cmd);
        getCommand("zbran").setTabCompleter(cmd);
        getLogger().info("EnderWeapon enabled - /zbran to get the blade.");
    }

    @Override
    public void onDisable() {
        getLogger().info("EnderWeapon disabled.");
    }

    public ItemStack createWeapon() {
        ItemStack item = new ItemStack(Material.NETHERITE_SWORD);
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return item;
        }
        meta.displayName(Component.text("Ender Blade")
                .color(NamedTextColor.DARK_PURPLE)
                .decoration(TextDecoration.ITALIC, false));
        meta.lore(java.util.List.of(
                Component.text("Right-click to teleport strike").color(NamedTextColor.LIGHT_PURPLE)
                        .decoration(TextDecoration.ITALIC, false),
                Component.text("Lightning hits your target").color(NamedTextColor.LIGHT_PURPLE)
                        .decoration(TextDecoration.ITALIC, false)
        ));
        meta.setUnbreakable(true);
        meta.getPersistentDataContainer().set(weaponKey, PersistentDataType.STRING, "true");
        Enchantment sharpness = Registry.ENCHANTMENT.get(NamespacedKey.minecraft("sharpness"));
        if (sharpness != null) {
            meta.addEnchant(sharpness, 6, true);
        }
        Enchantment fireAspect = Registry.ENCHANTMENT.get(NamespacedKey.minecraft("fire_aspect"));
        if (fireAspect != null) {
            meta.addEnchant(fireAspect, 2, true);
        }
        Enchantment unbreaking = Registry.ENCHANTMENT.get(NamespacedKey.minecraft("unbreaking"));
        if (unbreaking != null) {
            meta.addEnchant(unbreaking, 3, true);
        }
        item.setItemMeta(meta);
        return item;
    }

    public void giveWeapon(Player player) {
        player.getInventory().addItem(createWeapon());
        player.sendMessage(Component.text("You received the Ender Blade!").color(NamedTextColor.DARK_PURPLE));
    }
}
