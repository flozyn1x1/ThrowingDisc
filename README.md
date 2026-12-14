# ThrowingDiscCooldown

Paper plugin for the AetherCraft ThrowingDisc datapack (Minecraft/Paper 26.3).

## What it does

The datapack already stores the shared cooldown in the main scoreboard objective `td.cd`.
This plugin watches that score once per tick. When it increases (a disc was just thrown),
the plugin calls Bukkit/Paper's native item cooldown API for all five music-disc materials:

- `MUSIC_DISC_BLOCKS` (copper)
- `MUSIC_DISC_STRAD` (iron)
- `MUSIC_DISC_13` (golden)
- `MUSIC_DISC_WAIT` (diamond)
- `MUSIC_DISC_PIGSTEP` (netherite)

Minecraft then renders its normal item cooldown overlay on those items. The datapack remains
the source of truth for the cooldown; the plugin does not alter throwing, damage, flight,
returning, recipes, or item data.

## Install

1. Build the JAR using the GitHub Actions workflow (`Build ThrowingDiscCooldown`) or run
   `mvn clean package` with JDK 25 and Maven 3.9+.
2. Put `target/ThrowingDiscCooldown.jar` into the server's `plugins` folder.
3. Restart the Paper 26.3 server.
4. Keep the ThrowingDisc datapack enabled. Its scoreboard objective must be `td.cd`.
5. Check the startup log for `Enabled. Watching scoreboard objective 'td.cd'`.

## Important

This plugin expects the datapack cooldown to be set in scoreboard objective `td.cd`.
For a 2-second cooldown, the datapack's throw function should set `td.cd` to `40` ticks.
The plugin intentionally does not change that value. If your datapack still sets `60`, the
visual cooldown will correctly show 3 seconds because that is what the datapack is enforcing.
