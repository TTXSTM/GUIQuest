package dev.lussuria.quests.gui;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public final class QuestGuiHolder implements InventoryHolder {
    private Inventory inventory;
    private final int page;
    private final Map<Integer, String> questSlots;

    public QuestGuiHolder(int page, Map<Integer, String> questSlots) {
        this.page = page;
        this.questSlots = questSlots == null ? new HashMap<>() : new HashMap<>(questSlots);
    }

    @Override
    public Inventory getInventory() {
        return inventory;
    }

    public void setInventory(Inventory inventory) {
        this.inventory = inventory;
    }

    public int getPage() {
        return page;
    }

    public Map<Integer, String> getQuestSlots() {
        return Collections.unmodifiableMap(questSlots);
    }
}
