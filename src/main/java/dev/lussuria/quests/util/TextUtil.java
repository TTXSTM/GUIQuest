package dev.lussuria.quests.util;

import net.md_5.bungee.api.ChatColor;

public final class TextUtil {
    private TextUtil() {
    }

    public static String color(String input) {
        if (input == null) {
            return null;
        }
        return ChatColor.translateAlternateColorCodes('&', input);
    }
}
