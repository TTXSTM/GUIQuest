package dev.lussuria.quests.model.gui;

import java.util.Collections;
import java.util.List;

public final class GuiConfig {
    private final String title;
    private final int size;
    private final List<Integer> questSlots;
    private final GuiButton nextPage;
    private final GuiButton previousPage;
    private final GuiFiller filler;

    public GuiConfig(String title, int size, List<Integer> questSlots, GuiButton nextPage, GuiButton previousPage, GuiFiller filler) {
        this.title = title;
        this.size = size;
        this.questSlots = questSlots == null ? Collections.emptyList() : Collections.unmodifiableList(questSlots);
        this.nextPage = nextPage;
        this.previousPage = previousPage;
        this.filler = filler;
    }

    public String getTitle() {
        return title;
    }

    public int getSize() {
        return size;
    }

    public List<Integer> getQuestSlots() {
        return questSlots;
    }

    public GuiButton getNextPage() {
        return nextPage;
    }

    public GuiButton getPreviousPage() {
        return previousPage;
    }

    public GuiFiller getFiller() {
        return filler;
    }
}
