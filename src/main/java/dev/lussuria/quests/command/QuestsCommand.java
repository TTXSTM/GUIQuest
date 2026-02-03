package dev.lussuria.quests.command;

import dev.lussuria.quests.gui.QuestGui;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class QuestsCommand implements CommandExecutor {
    private final QuestGui questGui;

    public QuestsCommand(QuestGui questGui) {
        this.questGui = questGui;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can use this command.");
            return true;
        }
        questGui.open(player, 0);
        return true;
    }
}
