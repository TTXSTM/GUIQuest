package dev.lussuria.quests.listener;

import dev.lussuria.quests.model.QuestType;
import dev.lussuria.quests.service.QuestService;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;

public final class KillingListener implements Listener {
    private final QuestService questService;

    public KillingListener(QuestService questService) {
        this.questService = questService;
    }

    @EventHandler
    public void onDeath(EntityDeathEvent event) {
        Player killer = event.getEntity().getKiller();
        if (killer == null) {
            return;
        }
        questService.handleProgress(killer, QuestType.KILLING, event.getEntityType().name(), 1);
    }
}
