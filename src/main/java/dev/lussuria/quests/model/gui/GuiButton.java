package dev.lussuria.quests.model.gui;

import dev.lussuria.quests.model.ItemTemplate;

public final class GuiButton {
    private final int slot;
    private final ItemTemplate item;

    public GuiButton(int slot, ItemTemplate item) {
        this.slot = slot;
        this.item = item;
    }

    public int getSlot() {
        return slot;
    }

    public ItemTemplate getItem() {
        return item;
    }
}
