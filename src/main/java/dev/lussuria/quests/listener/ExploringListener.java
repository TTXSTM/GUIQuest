package dev.lussuria.quests.listener;

import dev.lussuria.quests.model.QuestType;
import dev.lussuria.quests.service.QuestService;
import org.bukkit.Location;
import org.bukkit.block.Biome;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class ExploringListener implements Listener {
    private final QuestService questService;
    private final Map<UUID, Biome> lastBiome = new ConcurrentHashMap<>();

    public ExploringListener(QuestService questService) {
        this.questService = questService;
    }

    @EventHandler(ignoreCancelled = true)
    public void onMove(PlayerMoveEvent event) {
        Location from = event.getFrom();
        Location to = event.getTo();
        if (to == null || from.getWorld() == null || to.getWorld() == null) {
            return;
        }
        if (!from.getWorld().equals(to.getWorld())) {
            return;
        }
        if (from.getBlockX() == to.getBlockX()
            && from.getBlockY() == to.getBlockY()
            && from.getBlockZ() == to.getBlockZ()) {
            return;
        }
        Biome biome = to.getBlock().getBiome();
        Biome previous = lastBiome.put(event.getPlayer().getUniqueId(), biome);
        if (previous == biome) {
            return;
        }
        questService.handleProgress(event.getPlayer(), QuestType.EXPLORING, biome.name(), 1);
    }
}
