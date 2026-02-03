package dev.lussuria.quests.papi;

import dev.lussuria.quests.QuestsPlugin;
import dev.lussuria.quests.data.PlayerQuestData;
import dev.lussuria.quests.service.QuestService;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.OfflinePlayer;

import java.util.concurrent.CompletableFuture;

public final class QuestsPlaceholderExpansion extends PlaceholderExpansion {
    private final QuestsPlugin plugin;
    private final QuestService questService;

    public QuestsPlaceholderExpansion(QuestsPlugin plugin, QuestService questService) {
        this.plugin = plugin;
        this.questService = questService;
    }

    @Override
    public String getIdentifier() {
        return "quests";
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
        CompletableFuture<PlayerQuestData> future = questService.getData(player.getUniqueId());
        PlayerQuestData data = future.getNow(null);
        if (data == null) {
            return "";
        }
        if (params.equalsIgnoreCase("completed_total")) {
            return String.valueOf(data.getCompletedSnapshot().size());
        }
        if (params.toLowerCase().startsWith("progress")) {
            String questId = params.substring("progress".length());
            if (questId.startsWith("_")) {
                questId = questId.substring(1);
            }
            if (questId.isBlank()) {
                return "0";
            }
            return String.valueOf(data.getProgress(questId));
        }
        return "";
    }
}
