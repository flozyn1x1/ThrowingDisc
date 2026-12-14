package com.aethercraft.throwingdisccooldown;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Score;
import org.bukkit.scoreboard.Scoreboard;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Mirrors the ThrowingDisc datapack's td.cd scoreboard into Minecraft's
 * native per-material item cooldown. Applying the same cooldown to every
 * disc material makes the client display one shared cooldown overlay.
 */
public final class ThrowingDiscCooldownPlugin extends JavaPlugin {
    private final Map<UUID, Integer> lastObservedCooldown = new HashMap<>();
    private final List<Material> discMaterials = new ArrayList<>();
    private String objectiveName;
    private int taskId = -1;
    private boolean warnedMissingObjective;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        objectiveName = getConfig().getString("scoreboard-objective", "td.cd");
        loadMaterials();

        long interval = Math.max(1L, getConfig().getLong("check-interval-ticks", 1L));
        taskId = Bukkit.getScheduler().scheduleSyncRepeatingTask(
                this, this::updateOnlinePlayers, 1L, interval);

        getLogger().info("Enabled. Watching scoreboard objective '" + objectiveName
                + "' and mirroring its cooldown to " + discMaterials.size() + " disc materials.");
    }

    private void loadMaterials() {
        discMaterials.clear();
        for (String name : getConfig().getStringList("materials")) {
            Material material = Material.matchMaterial(name);
            if (material == null || !material.isItem()) {
                getLogger().warning("Ignoring unknown/non-item material in config: " + name);
                continue;
            }
            if (!discMaterials.contains(material)) {
                discMaterials.add(material);
            }
        }
        if (discMaterials.isEmpty()) {
            getLogger().severe("No valid disc materials configured; cooldown overlay will not work.");
        }
    }

    private void updateOnlinePlayers() {
        Scoreboard scoreboard = Bukkit.getScoreboardManager().getMainScoreboard();
        Objective objective = scoreboard.getObjective(objectiveName);
        if (objective == null) {
            if (!warnedMissingObjective) {
                getLogger().warning("Scoreboard objective '" + objectiveName
                        + "' does not exist yet. It will be detected automatically after datapack load/reload.");
                warnedMissingObjective = true;
            }
            return;
        }
        warnedMissingObjective = false;

        for (Player player : Bukkit.getOnlinePlayers()) {
            Score score = objective.getScore((OfflinePlayer) player);
            int remaining = score.isScoreSet() ? Math.max(0, score.getScore()) : 0;
            int previous = lastObservedCooldown.getOrDefault(player.getUniqueId(), 0);

            // A rise means the datapack has just started/reset the shared cooldown.
            // Do not refresh it while it is counting down, or the bar would never finish.
            if (remaining > previous) {
                applyCooldown(player, remaining);
            }

            if (remaining > 0) {
                lastObservedCooldown.put(player.getUniqueId(), remaining);
            } else {
                lastObservedCooldown.remove(player.getUniqueId());
            }
        }
    }

    private void applyCooldown(Player player, int ticks) {
        if (ticks <= 0 || discMaterials.isEmpty()) return;
        for (Material material : discMaterials) {
            player.setCooldown(material, ticks);
        }
    }

    @Override
    public void onDisable() {
        if (taskId != -1) {
            Bukkit.getScheduler().cancelTask(taskId);
        }
        lastObservedCooldown.clear();
    }
}
