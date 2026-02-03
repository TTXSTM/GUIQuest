package dev.lussuria.quests.service;

import com.github.benmanes.caffeine.cache.AsyncLoadingCache;
import com.github.benmanes.caffeine.cache.Caffeine;
import dev.lussuria.quests.QuestsPlugin;
import dev.lussuria.quests.config.ConfigManager;
import dev.lussuria.quests.data.MongoQuestRepository;
import dev.lussuria.quests.data.PlayerQuestData;
import dev.lussuria.quests.model.ItemTemplate;
import dev.lussuria.quests.model.QuestDefinition;
import dev.lussuria.quests.model.QuestType;
import dev.lussuria.quests.util.PlaceholderService;
import dev.lussuria.quests.util.QuestPlaceholders;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.time.Duration;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public final class QuestService {
    private final QuestsPlugin plugin;
    private final ConfigManager configManager;
    private final MongoQuestRepository repository;
    private final PlaceholderService placeholderService;
    private AsyncLoadingCache<UUID, PlayerQuestData> cache;

    public QuestService(QuestsPlugin plugin, ConfigManager configManager, MongoQuestRepository repository, PlaceholderService placeholderService) {
        this.plugin = plugin;
        this.configManager = configManager;
        this.repository = repository;
        this.placeholderService = placeholderService;
        buildCache();
    }

    public void rebuildCache() {
        buildCache();
    }

    private void buildCache() {
        int maxSize = Math.max(100, configManager.getMainConfig().getInt("cache.max-size", 5000));
        int expireMinutes = Math.max(1, configManager.getMainConfig().getInt("cache.expire-after-minutes", 30));
        this.cache = Caffeine.newBuilder()
            .maximumSize(maxSize)
            .expireAfterAccess(Duration.ofMinutes(expireMinutes))
            .buildAsync((uuid, executor) -> repository.load(uuid));
    }

    public CompletableFuture<PlayerQuestData> getData(UUID uuid) {
        return cache.get(uuid);
    }

    public CompletableFuture<Void> save(PlayerQuestData data) {
        return repository.save(data);
    }

    public Map<String, QuestDefinition> getQuests() {
        return configManager.getQuests();
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }

    public QuestDefinition getQuest(String id) {
        return configManager.getQuests().get(id);
    }

    public CompletableFuture<Void> setActiveQuest(Player player, String questId) {
        return getData(player.getUniqueId()).thenApply(data -> {
            synchronized (data) {
                data.setActiveQuestId(questId);
            }
            repository.save(data).exceptionally(ex -> {
                plugin.getLogger().warning("Failed to save active quest for " + player.getName() + ": " + ex.getMessage());
                return null;
            });
            return null;
        });
    }

    public void setProgress(Player player, String questId, int value) {
        QuestDefinition quest = getQuest(questId);
        if (quest == null) {
            return;
        }
        getData(player.getUniqueId()).thenAccept(data -> {
            synchronized (data) {
                data.setProgress(questId, value);
                if (value >= quest.getRequiredAmount()) {
                    data.markCompleted(questId);
                }
            }
            repository.save(data);
        });
    }

    public void resetQuest(Player player, String questId) {
        getData(player.getUniqueId()).thenAccept(data -> {
            synchronized (data) {
                data.resetQuest(questId);
            }
            repository.save(data);
        });
    }

    public void handleProgress(Player player, QuestType type, String target, int amount) {
        if (player == null) {
            return;
        }
        String normalizedTarget = target == null ? "ANY" : target.toUpperCase(Locale.ROOT);
        for (QuestDefinition quest : getQuests().values()) {
            if (quest.getType() != type) {
                continue;
            }
            String questTarget = quest.getTarget().toUpperCase(Locale.ROOT);
            if (!questTarget.equals("ANY") && !questTarget.equals(normalizedTarget)) {
                continue;
            }
            addProgress(player, quest, amount);
        }
    }

    private void addProgress(Player player, QuestDefinition quest, int amount) {
        getData(player.getUniqueId()).thenAccept(data -> {
            boolean completedNow;
            int progress;
            synchronized (data) {
                if (data.isCompleted(quest.getId())) {
                    return;
                }
                progress = data.incrementProgress(quest.getId(), amount);
                completedNow = progress >= quest.getRequiredAmount();
                if (completedNow) {
                    data.markCompleted(quest.getId());
                }
            }
            repository.save(data);
            if (completedNow) {
                rewardPlayer(player, quest);
            }
        });
    }

    private void rewardPlayer(Player player, QuestDefinition quest) {
        Bukkit.getScheduler().runTask(plugin, () -> {
            if (quest.getRewardCommand() != null && !quest.getRewardCommand().isBlank()) {
                String command = quest.getRewardCommand().replace("%player%", player.getName());
                command = placeholderService.applyPlaceholders(player, command);
                Bukkit.dispatchCommand(Bukkit.getConsoleSender(), command);
            }
            for (ItemTemplate reward : quest.getRewardItems()) {
                if (reward == null) {
                    continue;
                }
                var stack = reward.build(text -> placeholderService.applyPlaceholders(player, text));
                Map<Integer, org.bukkit.inventory.ItemStack> leftover = player.getInventory().addItem(stack);
                if (!leftover.isEmpty()) {
                    leftover.values().forEach(item -> player.getWorld().dropItemNaturally(player.getLocation(), item));
                }
            }
        });
    }

    public String resolveStatus(PlayerQuestData data, QuestDefinition quest) {
        if (data.isCompleted(quest.getId())) {
            return "Completed";
        }
        String active = data.getActiveQuestId();
        if (active != null && active.equals(quest.getId())) {
            return "In Progress";
        }
        return "Available";
    }

    public String applyQuestPlaceholders(PlayerQuestData data, QuestDefinition quest, String text) {
        int progress = data.getProgress(quest.getId());
        String status = resolveStatus(data, quest);
        return QuestPlaceholders.apply(text, progress, quest.getRequiredAmount(), status);
    }
}
