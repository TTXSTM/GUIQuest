package dev.lussuria.quests.config;

import dev.lussuria.quests.QuestsPlugin;
import dev.lussuria.quests.model.ItemTemplate;
import dev.lussuria.quests.model.QuestDefinition;
import dev.lussuria.quests.model.QuestType;
import dev.lussuria.quests.model.gui.GuiButton;
import dev.lussuria.quests.model.gui.GuiConfig;
import dev.lussuria.quests.model.gui.GuiFiller;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.LinkedHashMap;

public final class ConfigManager {
    private final QuestsPlugin plugin;
    private GuiConfig guiConfig;
    private Map<String, QuestDefinition> quests = new LinkedHashMap<>();

    public ConfigManager(QuestsPlugin plugin) {
        this.plugin = plugin;
    }

    public void reloadAll() {
        plugin.reloadConfig();
        this.guiConfig = loadGuiConfig();
        this.quests = loadQuests();
    }

    public FileConfiguration getMainConfig() {
        return plugin.getConfig();
    }

    public GuiConfig getGuiConfig() {
        return guiConfig;
    }

    public Map<String, QuestDefinition> getQuests() {
        return quests;
    }

    private GuiConfig loadGuiConfig() {
        File file = new File(plugin.getDataFolder(), "gui.yml");
        if (!file.exists()) {
            plugin.saveResource("gui.yml", false);
        }
        YamlConfiguration config = YamlConfiguration.loadConfiguration(file);
        ConfigurationSection gui = config.getConfigurationSection("gui");
        if (gui == null) {
            return new GuiConfig("&b&lQuests", 54, List.of(), null, null, null);
        }
        String title = gui.getString("title", "&b&lQuests");
        int size = gui.getInt("size", 54);
        List<Integer> questSlots = gui.getIntegerList("quest-slots");

        ConfigurationSection nextSection = gui.getConfigurationSection("next-page");
        GuiButton nextPage = null;
        if (nextSection != null) {
            int slot = nextSection.getInt("slot", 50);
            ItemTemplate item = ItemTemplate.fromConfig(nextSection);
            nextPage = new GuiButton(slot, item);
        }

        ConfigurationSection prevSection = gui.getConfigurationSection("previous-page");
        GuiButton previousPage = null;
        if (prevSection != null) {
            int slot = prevSection.getInt("slot", 48);
            ItemTemplate item = ItemTemplate.fromConfig(prevSection);
            previousPage = new GuiButton(slot, item);
        }

        ConfigurationSection fillerSection = gui.getConfigurationSection("filler");
        GuiFiller filler = null;
        if (fillerSection != null) {
            List<Integer> slots = fillerSection.getIntegerList("slots");
            ItemTemplate item = ItemTemplate.fromConfig(fillerSection);
            filler = new GuiFiller(slots, item);
        }

        return new GuiConfig(title, size, questSlots, nextPage, previousPage, filler);
    }

    private Map<String, QuestDefinition> loadQuests() {
        File file = new File(plugin.getDataFolder(), "quests.yml");
        if (!file.exists()) {
            plugin.saveResource("quests.yml", false);
        }
        YamlConfiguration config = YamlConfiguration.loadConfiguration(file);
        Map<String, QuestDefinition> loaded = new LinkedHashMap<>();
        for (String key : config.getKeys(false)) {
            ConfigurationSection section = config.getConfigurationSection(key);
            if (section == null) {
                continue;
            }
            String id = section.getString("id", key);
            String typeRaw = section.getString("type", "MINING");
            QuestType type;
            try {
                type = QuestType.valueOf(typeRaw.toUpperCase(Locale.ROOT));
            } catch (IllegalArgumentException ex) {
                plugin.getLogger().warning("Unknown quest type for " + id + ": " + typeRaw);
                continue;
            }
            String target = section.getString("target", "ANY");
            int required = section.getInt("required-amount", 1);
            String rewardCommand = section.getString("reward-command", "");
            List<ItemTemplate> rewardItems = new ArrayList<>();
            ConfigurationSection rewardItemsSection = section.getConfigurationSection("reward-items");
            if (rewardItemsSection != null) {
                for (String itemKey : rewardItemsSection.getKeys(false)) {
                    ConfigurationSection itemSection = rewardItemsSection.getConfigurationSection(itemKey);
                    if (itemSection != null) {
                        rewardItems.add(ItemTemplate.fromConfig(itemSection));
                    }
                }
            } else {
                List<Map<?, ?>> legacyList = section.getMapList("reward-items");
                for (Map<?, ?> entry : legacyList) {
                    YamlConfiguration temp = new YamlConfiguration();
                    ConfigurationSection tempSection = temp.createSection("item", entry);
                    rewardItems.add(ItemTemplate.fromConfig(tempSection));
                }
            }
            ItemTemplate guiItem = ItemTemplate.fromConfig(section.getConfigurationSection("gui-item"));
            QuestDefinition quest = new QuestDefinition(id, type, target, required, rewardCommand, rewardItems, guiItem);
            loaded.put(id, quest);
        }
        return loaded;
    }
}
