package dev.lussuria.quests.model;

import java.util.Collections;
import java.util.List;

public final class QuestDefinition {
    private final String id;
    private final QuestType type;
    private final String target;
    private final int requiredAmount;
    private final String rewardCommand;
    private final List<ItemTemplate> rewardItems;
    private final ItemTemplate guiItem;

    public QuestDefinition(String id, QuestType type, String target, int requiredAmount, String rewardCommand, List<ItemTemplate> rewardItems, ItemTemplate guiItem) {
        this.id = id;
        this.type = type;
        this.target = target == null ? "ANY" : target;
        this.requiredAmount = requiredAmount;
        this.rewardCommand = rewardCommand == null ? "" : rewardCommand;
        this.rewardItems = rewardItems == null ? Collections.emptyList() : Collections.unmodifiableList(rewardItems);
        this.guiItem = guiItem;
    }

    public String getId() {
        return id;
    }

    public QuestType getType() {
        return type;
    }

    public String getTarget() {
        return target;
    }

    public int getRequiredAmount() {
        return requiredAmount;
    }

    public String getRewardCommand() {
        return rewardCommand;
    }

    public List<ItemTemplate> getRewardItems() {
        return rewardItems;
    }

    public ItemTemplate getGuiItem() {
        return guiItem;
    }
}
