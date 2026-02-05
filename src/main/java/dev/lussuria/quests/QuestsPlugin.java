package dev.lussuria.quests;

import com.mongodb.reactivestreams.client.MongoClient;
import com.mongodb.reactivestreams.client.MongoClients;
import com.mongodb.reactivestreams.client.MongoCollection;
import com.mongodb.reactivestreams.client.MongoDatabase;
import dev.lussuria.quests.command.QuestAdminCommand;
import dev.lussuria.quests.command.QuestsCommand;
import dev.lussuria.quests.config.ConfigManager;
import dev.lussuria.quests.data.MongoQuestRepository;
import dev.lussuria.quests.gui.QuestGui;
import dev.lussuria.quests.gui.QuestGuiListener;
import dev.lussuria.quests.listener.ExploringListener;
import dev.lussuria.quests.listener.KillingListener;
import dev.lussuria.quests.listener.MiningListener;
import dev.lussuria.quests.listener.PlayerDataListener;
import dev.lussuria.quests.listener.RunningListener;
import dev.lussuria.quests.papi.QuestsPlaceholderExpansion;
import dev.lussuria.quests.papi.QuestsProgressPlaceholderExpansion;
import dev.lussuria.quests.service.QuestService;
import dev.lussuria.quests.util.PlaceholderService;
import org.bson.Document;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

public final class QuestsPlugin extends JavaPlugin {
    private MongoClient mongoClient;
    private ConfigManager configManager;
    private PlaceholderService placeholderService;
    private QuestService questService;
    private QuestGui questGui;
    private QuestsPlaceholderExpansion placeholderExpansion;
    private QuestsProgressPlaceholderExpansion progressExpansion;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        saveResource("gui.yml", false);
        saveResource("quests.yml", false);

        this.configManager = new ConfigManager(this);
        configManager.reloadAll();

        this.placeholderService = new PlaceholderService();

        setupMongo();
        this.questService = new QuestService(this, configManager, buildRepository(), placeholderService);
        this.questGui = new QuestGui(this, questService, placeholderService);

        registerCommands();
        registerListeners();
        hookPlaceholderApi();
    }

    @Override
    public void onDisable() {
        if (placeholderExpansion != null && placeholderExpansion.isRegistered()) {
            placeholderExpansion.unregister();
        }
        if (mongoClient != null) {
            mongoClient.close();
        }
    }

    private void setupMongo() {
        String uri = getConfig().getString("mongo.uri", "mongodb://localhost:27017");
        this.mongoClient = MongoClients.create(uri);
    }

    private MongoQuestRepository buildRepository() {
        String databaseName = getConfig().getString("mongo.database", "quests");
        String collectionName = getConfig().getString("mongo.collection", "player_quests");
        MongoDatabase database = mongoClient.getDatabase(databaseName);
        MongoCollection<Document> collection = database.getCollection(collectionName);
        return new MongoQuestRepository(collection);
    }

    private void registerCommands() {
        if (getCommand("quests") != null) {
            getCommand("quests").setExecutor(new QuestsCommand(questGui));
        }
        if (getCommand("questadmin") != null) {
            QuestAdminCommand admin = new QuestAdminCommand(questService, configManager, this::reloadAll);
            getCommand("questadmin").setExecutor(admin);
            getCommand("questadmin").setTabCompleter(admin);
        }
    }

    private void registerListeners() {
        var pluginManager = Bukkit.getPluginManager();
        pluginManager.registerEvents(new QuestGuiListener(questService, questGui), this);
        pluginManager.registerEvents(new PlayerDataListener(questService), this);
        pluginManager.registerEvents(new MiningListener(questService), this);
        pluginManager.registerEvents(new KillingListener(questService), this);
        pluginManager.registerEvents(new RunningListener(questService), this);
        pluginManager.registerEvents(new ExploringListener(questService), this);
    }

    private void hookPlaceholderApi() {
        placeholderService.refreshAvailability();
        if (placeholderService.isPlaceholderApiAvailable()) {
            if (placeholderExpansion == null) {
                placeholderExpansion = new QuestsPlaceholderExpansion(this, questService);
            }
            if (!placeholderExpansion.isRegistered()) {
                placeholderExpansion.register();
            }
            if (progressExpansion == null) {
                progressExpansion = new QuestsProgressPlaceholderExpansion(this, questService);
            }
            if (!progressExpansion.isRegistered()) {
                progressExpansion.register();
            }
        }
    }

    public void reloadAll() {
        reloadConfig();
        configManager.reloadAll();
        placeholderService.refreshAvailability();
        questService.rebuildCache();
        hookPlaceholderApi();
    }
}
