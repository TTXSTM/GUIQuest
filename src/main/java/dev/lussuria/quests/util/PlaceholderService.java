package dev.lussuria.quests.util;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.lang.reflect.Method;

public final class PlaceholderService {
    private volatile boolean placeholderApiAvailable;
    private volatile Method placeholderMethod;

    public PlaceholderService() {
        this.placeholderApiAvailable = Bukkit.getPluginManager().getPlugin("PlaceholderAPI") != null;
    }

    public void refreshAvailability() {
        Plugin plugin = Bukkit.getPluginManager().getPlugin("PlaceholderAPI");
        this.placeholderApiAvailable = plugin != null && plugin.isEnabled();
        this.placeholderMethod = null;
        if (placeholderApiAvailable) {
            try {
                Class<?> apiClass = Class.forName("me.clip.placeholderapi.PlaceholderAPI");
                this.placeholderMethod = apiClass.getMethod("setPlaceholders", Player.class, String.class);
            } catch (ClassNotFoundException | NoSuchMethodException ignored) {
                this.placeholderApiAvailable = false;
            }
        }
    }

    public boolean isPlaceholderApiAvailable() {
        return placeholderApiAvailable;
    }

    public String applyPlaceholders(Player player, String text) {
        if (text == null) {
            return null;
        }
        String colored = TextUtil.color(text);
        if (!placeholderApiAvailable || player == null || placeholderMethod == null) {
            return colored;
        }
        try {
            return (String) placeholderMethod.invoke(null, player, colored);
        } catch (Exception ignored) {
            return colored;
        }
    }
}
