package dev.lussuria.quests.listener;

import dev.lussuria.quests.data.PlayerQuestData;
import dev.lussuria.quests.service.QuestService;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public final class PlayerDataListener implements Listener {
    private final QuestService questService;

    public PlayerDataListener(QuestService questService) {
        this.questService = questService;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        questService.getData(event.getPlayer().getUniqueId());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        questService.getData(event.getPlayer().getUniqueId()).thenAccept(data -> questService.save(data));
    }
}
