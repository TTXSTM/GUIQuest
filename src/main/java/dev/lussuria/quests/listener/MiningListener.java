package dev.lussuria.quests.listener;

import dev.lussuria.quests.model.QuestType;
import dev.lussuria.quests.service.QuestService;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;

public final class MiningListener implements Listener {
    private final QuestService questService;

    public MiningListener(QuestService questService) {
        this.questService = questService;
    }

    @EventHandler(ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        questService.handleProgress(event.getPlayer(), QuestType.MINING, event.getBlock().getType().name(), 1);
    }
}
