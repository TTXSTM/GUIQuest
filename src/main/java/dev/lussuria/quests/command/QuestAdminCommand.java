package dev.lussuria.quests.command;

import dev.lussuria.quests.config.ConfigManager;
import dev.lussuria.quests.service.QuestService;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public final class QuestAdminCommand implements CommandExecutor, TabCompleter {
    private final QuestService questService;
    private final ConfigManager configManager;
    private final Runnable reloadAction;

    public QuestAdminCommand(QuestService questService, ConfigManager configManager, Runnable reloadAction) {
        this.questService = questService;
        this.configManager = configManager;
        this.reloadAction = reloadAction;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("quests.admin")) {
            sender.sendMessage("You don't have permission to do that.");
            return true;
        }
        if (args.length == 0) {
            sendUsage(sender);
            return true;
        }
        String sub = args[0].toLowerCase(Locale.ROOT);
        switch (sub) {
            case "setprogress" -> handleSetProgress(sender, args);
            case "reset" -> handleReset(sender, args);
            case "reload" -> handleReload(sender);
            default -> sendUsage(sender);
        }
        return true;
    }

    private void handleSetProgress(CommandSender sender, String[] args) {
        if (args.length < 4) {
            sender.sendMessage("Usage: /questadmin setprogress <player> <id> <value>");
            return;
        }
        Player target = Bukkit.getPlayerExact(args[1]);
        if (target == null) {
            sender.sendMessage("Player not found.");
            return;
        }
        String questId = args[2];
        int value;
        try {
            value = Integer.parseInt(args[3]);
        } catch (NumberFormatException ex) {
            sender.sendMessage("Value must be a number.");
            return;
        }
        if (configManager.getQuests().get(questId) == null) {
            sender.sendMessage("Unknown quest id.");
            return;
        }
        questService.setProgress(target, questId, value);
        sender.sendMessage("Updated progress for " + target.getName() + " on " + questId + ".");
    }

    private void handleReset(CommandSender sender, String[] args) {
        if (args.length < 3) {
            sender.sendMessage("Usage: /questadmin reset <player> <id>");
            return;
        }
        Player target = Bukkit.getPlayerExact(args[1]);
        if (target == null) {
            sender.sendMessage("Player not found.");
            return;
        }
        String questId = args[2];
        if (configManager.getQuests().get(questId) == null) {
            sender.sendMessage("Unknown quest id.");
            return;
        }
        questService.resetQuest(target, questId);
        sender.sendMessage("Reset quest " + questId + " for " + target.getName() + ".");
    }

    private void handleReload(CommandSender sender) {
        reloadAction.run();
        sender.sendMessage("Quests configs reloaded.");
    }

    private void sendUsage(CommandSender sender) {
        sender.sendMessage("/questadmin setprogress <player> <id> <value>");
        sender.sendMessage("/questadmin reset <player> <id>");
        sender.sendMessage("/questadmin reload");
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!sender.hasPermission("quests.admin")) {
            return List.of();
        }
        if (args.length == 1) {
            return List.of("setprogress", "reset", "reload").stream()
                .filter(s -> s.startsWith(args[0].toLowerCase(Locale.ROOT)))
                .collect(Collectors.toList());
        }
        if (args.length == 2 && ("setprogress".equalsIgnoreCase(args[0]) || "reset".equalsIgnoreCase(args[0]))) {
            return Bukkit.getOnlinePlayers().stream()
                .map(Player::getName)
                .filter(name -> name.toLowerCase(Locale.ROOT).startsWith(args[1].toLowerCase(Locale.ROOT)))
                .collect(Collectors.toList());
        }
        if (args.length == 3 && ("setprogress".equalsIgnoreCase(args[0]) || "reset".equalsIgnoreCase(args[0]))) {
            return new ArrayList<>(configManager.getQuests().keySet()).stream()
                .filter(id -> id.toLowerCase(Locale.ROOT).startsWith(args[2].toLowerCase(Locale.ROOT)))
                .collect(Collectors.toList());
        }
        return List.of();
    }
}
