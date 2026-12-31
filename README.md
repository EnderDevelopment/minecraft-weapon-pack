# Minecraft Weapon Pack - Ender Blade Plugin

A Minecraft server plugin (Paper/Spigot 1.21) that adds a custom legendary weapon, the Ender Blade, to your server. The Ender Blade is an unbreakable netherite sword with enhanced sharpness, fire aspect and unbreaking enchantments, featuring a right-click teleport strike ability that calls down lightning on the targeted entity with portal particles and enderman teleport sounds, an ability cooldown system, and a `/zbran` command with player targeting and tab completion for giving the weapon to players.

## Install

1. Build the plugin with Maven (Java 21 required):
   - Run `mvn package` in the project root.
   - The compiled JAR is created at `target/plugin.jar`.
2. Copy `plugin.jar` into the `plugins` folder of your Paper or Spigot 1.21+ server.
3. Restart the server. The plugin registers itself as `EnderWeapon` and logs "EnderWeapon enabled" on startup.

## Use

1. Give yourself the weapon with the command:
   - `/zbran` - gives the Ender Blade to you (requires the `enderweapon.give` permission, default: operators).
   - `/zbran <player>` - gives the Ender Blade to another online player.
2. Use the special ability:
   - Hold the Ender Blade in your main hand and right-click (air or block).
   - The plugin finds the nearest entity in your line of sight (up to ~25 blocks) and strikes it with lightning, spawns portal particles and plays an enderman teleport sound.
   - If no target is directly aimed at, a fallback check damages a suitable entity within 4 blocks in front of you.
   - The ability has a 5-second cooldown; the remaining time is shown in the action bar.
3. Tab completion suggests online player names for `/zbran <player>`.

---

More Minecraft plugin projects by EnderDevelopment: https://github.com/EnderDevelopment

Project page: https://dash.enderdevelopment.com/community/21b92f37-686e-482d-8aad-ff6c6756e9f1?utm_source=github&utm_medium=readme&utm_campaign=auto_publish&utm_content=21b92f37-686e-482d-8aad-ff6c6756e9f1
