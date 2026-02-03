package dev.lussuria.quests.gui;

import dev.lussuria.quests.model.gui.GuiConfig;
import dev.lussuria.quests.service.QuestService;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;

public final class QuestGuiListener implements Listener {
    private final QuestService questService;
    private final QuestGui questGui;

    public QuestGuiListener(QuestService questService, QuestGui questGui) {
        this.questService = questService;
        this.questGui = questGui;
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        Inventory top = event.getView().getTopInventory();
        if (!(top.getHolder() instanceof QuestGuiHolder holder)) {
            return;
        }
        event.setCancelled(true);
        if (event.getClickedInventory() == null || event.getClickedInventory() != top) {
            return;
        }
        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }
        int slot = event.getSlot();
        GuiConfig guiConfig = questService.getConfigManager().getGuiConfig();
        if (guiConfig.getNextPage() != null && slot == guiConfig.getNextPage().getSlot()) {
            questGui.open(player, holder.getPage() + 1);
            return;
        }
        if (guiConfig.getPreviousPage() != null && slot == guiConfig.getPreviousPage().getSlot()) {
            questGui.open(player, Math.max(0, holder.getPage() - 1));
            return;
        }
        String questId = holder.getQuestSlots().get(slot);
        if (questId != null) {
            questService.setActiveQuest(player, questId)
                .thenRun(() -> {
                    org.bukkit.Bukkit.getScheduler().runTask(questGui.getPlugin(), () -> {
                        questGui.open(player, holder.getPage());
                    });
                });
        }
    }
}
