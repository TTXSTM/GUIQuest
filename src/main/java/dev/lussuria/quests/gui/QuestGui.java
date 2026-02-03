package dev.lussuria.quests.gui;

import dev.lussuria.quests.QuestsPlugin;
import dev.lussuria.quests.model.ItemTemplate;
import dev.lussuria.quests.model.QuestDefinition;
import dev.lussuria.quests.model.gui.GuiButton;
import dev.lussuria.quests.model.gui.GuiConfig;
import dev.lussuria.quests.model.gui.GuiFiller;
import dev.lussuria.quests.service.QuestService;
import dev.lussuria.quests.util.PlaceholderService;
import dev.lussuria.quests.util.TextUtil;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class QuestGui {
    private final QuestsPlugin plugin;
    private final QuestService questService;
    private final PlaceholderService placeholderService;

    public QuestGui(QuestsPlugin plugin, QuestService questService, PlaceholderService placeholderService) {
        this.plugin = plugin;
        this.questService = questService;
        this.placeholderService = placeholderService;
    }

    public QuestsPlugin getPlugin() {
        return plugin;
    }

    public void open(Player player, int page) {
        questService.getData(player.getUniqueId()).thenAccept(data -> {
            Bukkit.getScheduler().runTask(plugin, () -> {
                if (!player.isOnline()) {
                    return;
                }
                GuiConfig guiConfig = questService.getConfigManager().getGuiConfig();
                List<QuestDefinition> quests = new ArrayList<>(questService.getQuests().values());
                List<Integer> questSlots = guiConfig.getQuestSlots();
                int perPage = Math.max(1, questSlots.size());
                int totalPages = (int) Math.ceil(quests.size() / (double) perPage);
                int safePage = Math.max(0, Math.min(page, Math.max(0, totalPages - 1)));

                Map<Integer, String> questSlotMap = new HashMap<>();
                QuestGuiHolder holder = new QuestGuiHolder(safePage, questSlotMap);
                String title = placeholderService.applyPlaceholders(player, guiConfig.getTitle());
                Inventory inventory = Bukkit.createInventory(holder, guiConfig.getSize(), TextUtil.color(title));
                holder.setInventory(inventory);

                applyFiller(guiConfig, player, inventory);
                applyNavigation(guiConfig, player, inventory, safePage, totalPages);

                if (!questSlots.isEmpty()) {
                    int startIndex = safePage * perPage;
                    for (int i = 0; i < perPage; i++) {
                        int questIndex = startIndex + i;
                        if (questIndex >= quests.size()) {
                            break;
                        }
                        QuestDefinition quest = quests.get(questIndex);
                        int slot = questSlots.get(i);
                        String questId = quest.getId();
                        questSlotMap.put(slot, questId);
                        ItemTemplate itemTemplate = quest.getGuiItem();
                        if (itemTemplate == null) {
                            continue;
                        }
                        var item = itemTemplate.build(text -> {
                            String internal = questService.applyQuestPlaceholders(data, quest, text);
                            return placeholderService.applyPlaceholders(player, internal);
                        });
                        inventory.setItem(slot, item);
                    }
                }

                player.openInventory(inventory);
            });
        });
    }

    private void applyFiller(GuiConfig guiConfig, Player player, Inventory inventory) {
        GuiFiller filler = guiConfig.getFiller();
        if (filler == null || filler.getItem() == null) {
            return;
        }
        var item = filler.getItem().build(text -> placeholderService.applyPlaceholders(player, text));
        for (Integer slot : filler.getSlots()) {
            if (slot == null) {
                continue;
            }
            if (slot < 0 || slot >= inventory.getSize()) {
                continue;
            }
            inventory.setItem(slot, item);
        }
    }

    private void applyNavigation(GuiConfig guiConfig, Player player, Inventory inventory, int page, int totalPages) {
        applyNavItem(guiConfig.getPreviousPage(), player, inventory, page > 0, page, totalPages);
        applyNavItem(guiConfig.getNextPage(), player, inventory, page + 1 < totalPages, page, totalPages);
    }

    private void applyNavItem(GuiButton button, Player player, Inventory inventory, boolean enabled, int page, int totalPages) {
        if (button == null || button.getItem() == null) {
            return;
        }
        int slot = button.getSlot();
        if (slot < 0 || slot >= inventory.getSize()) {
            return;
        }
        if (!enabled) {
            return;
        }
        var item = button.getItem().build(text -> {
            String withPage = text.replace("%page%", String.valueOf(page + 1))
                .replace("%total_pages%", String.valueOf(Math.max(1, totalPages)))
                .replace("%next_page%", String.valueOf(page + 2))
                .replace("%previous_page%", String.valueOf(Math.max(1, page)));
            return placeholderService.applyPlaceholders(player, withPage);
        });
        inventory.setItem(slot, item);
    }
}
