package dev.lussuria.quests.model.gui;

import dev.lussuria.quests.model.ItemTemplate;

import java.util.Collections;
import java.util.List;

public final class GuiFiller {
    private final List<Integer> slots;
    private final ItemTemplate item;

    public GuiFiller(List<Integer> slots, ItemTemplate item) {
        this.slots = slots == null ? Collections.emptyList() : Collections.unmodifiableList(slots);
        this.item = item;
    }

    public List<Integer> getSlots() {
        return slots;
    }

    public ItemTemplate getItem() {
        return item;
    }
}
