package dev.lussuria.quests.papi;

import dev.lussuria.quests.QuestsPlugin;
import dev.lussuria.quests.data.PlayerQuestData;
import dev.lussuria.quests.service.QuestService;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.OfflinePlayer;

import java.util.concurrent.CompletableFuture;

public final class QuestsProgressPlaceholderExpansion extends PlaceholderExpansion {
    private final QuestsPlugin plugin;
    private final QuestService questService;

    public QuestsProgressPlaceholderExpansion(QuestsPlugin plugin, QuestService questService) {
        this.plugin = plugin;
        this.questService = questService;
    }

    @Override
    public String getIdentifier() {
        return "questsprogress";
    }

    @Override
    public String getAuthor() {
        return String.join(", ", plugin.getDescription().getAuthors());
    }

    @Override
    public String getVersion() {
        return plugin.getDescription().getVersion();
    }

    @Override
    public String onRequest(OfflinePlayer player, String params) {
        if (player == null || params == null) {
            return "";
        }
        String questId = params.trim();
        if (questId.isBlank()) {
            return "0";
        }
        CompletableFuture<PlayerQuestData> future = questService.getData(player.getUniqueId());
        PlayerQuestData data = future.getNow(null);
        if (data == null) {
            return "";
        }
        return String.valueOf(data.getProgress(questId));
    }
}
