package com.enderdevelopment.plugin;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LightningStrike;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.util.Vector;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

public class WeaponListener implements Listener {

    private final Main plugin;
    private final NamespacedKey weaponKey;
    private final Map<UUID, Long> cooldowns = new HashMap<>();
    private static final long COOLDOWN_MS = 5000;

    public WeaponListener(Main plugin, NamespacedKey weaponKey) {
        this.plugin = plugin;
        this.weaponKey = weaponKey;
    }

    public boolean isWeapon(ItemStack item) {
        if (item == null || !item.hasItemMeta()) {
            return false;
        }
        String tag = item.getItemMeta().getPersistentDataContainer().get(weaponKey, PersistentDataType.STRING);
        return "true".equals(tag);
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) {
            return;
        }
        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }
        ItemStack item = event.getItem();
        if (!isWeapon(item)) {
            return;
        }
        Player player = event.getPlayer();
        long now = System.currentTimeMillis();
        long last = cooldowns.getOrDefault(player.getUniqueId(), 0L);
        if (now - last < COOLDOWN_MS) {
            long left = (COOLDOWN_MS - (now - last)) / 1000 + 1;
            player.sendActionBar(Component.text("Teleport strike ready in " + left + "s")
                    .color(NamedTextColor.GRAY));
            return;
        }
        cooldowns.put(player.getUniqueId(), now);
        event.setCancelled(true);

        Entity target = findTarget(player);
        if (target == null) {
            player.sendMessage(Component.text("No target in sight.").color(NamedTextColor.GRAY));
            return;
        }

        player.getWorld().strikeLightning(target.getLocation());
        player.getWorld().spawnParticle(Particle.PORTAL, player.getLocation().add(0, 1, 0),
                40, 0.3, 0.6, 0.3, 0.5);
        player.playSound(player.getLocation(), Sound.ENTITY_ENDERMAN_TELEPORT, 1.0f, 1.2f);
        player.sendMessage(Component.text("Ender strike on " + target.getName() + "!")
                .color(NamedTextColor.DARK_PURPLE));
    }

    private Entity findTarget(Player player) {
        Entity nearest = null;
        double best = 25.0;
        Vector eye = player.getEyeLocation().toVector();
        Vector dir = player.getEyeLocation().getDirection().normalize();
        for (Entity entity : player.getWorld().getNearbyEntities(player.getLocation(), 8, 6, 8)) {
            if (entity.equals(player) || entity instanceof LightningStrike) {
                continue;
            }
            Vector to = entity.getLocation().toVector().add(new Vector(0, 1, 0)).subtract(eye);
            double dist = to.length();
            if (dist > best || dist < 0.1) {
                continue;
            }
            if (dir.dot(to.normalize()) < 0.95) {
                continue;
            }
            nearest = entity;
            best = dist;
        }
        if (nearest != null) {
            return nearest;
        }
        // Fallback: damage anything within 4 blocks in front
        for (Entity entity : player.getNearbyEntities(4, 3, 4)) {
            if (entity instanceof Player || entity.hasMetadata("npc")) {
                continue;
            }
            Vector to = entity.getLocation().toVector().subtract(eye).normalize();
            if (dir.dot(to) > 0.6) {
                return entity;
            }
        }
        return null;
    }
}
