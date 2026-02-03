package dev.lussuria.quests.listener;

import dev.lussuria.quests.model.QuestType;
import dev.lussuria.quests.service.QuestService;
import org.bukkit.Location;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;

public final class RunningListener implements Listener {
    private final QuestService questService;

    public RunningListener(QuestService questService) {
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
        double distance = from.distance(to);
        int amount = (int) Math.max(1, Math.round(distance));
        questService.handleProgress(event.getPlayer(), QuestType.RUNNING, "ANY", amount);
    }
}
