package dev.lussuria.quests.util;

import java.text.DecimalFormat;

public final class QuestPlaceholders {
    private static final DecimalFormat PERCENT_FORMAT = new DecimalFormat("0");

    private QuestPlaceholders() {
    }

    public static String apply(String input, int progress, int required, String status) {
        if (input == null) {
            return null;
        }
        int safeRequired = Math.max(1, required);
        double percent = Math.min(100D, (progress * 100D) / safeRequired);
        String percentage = PERCENT_FORMAT.format(percent);
        return input
            .replace("%progress%", String.valueOf(progress))
            .replace("%required%", String.valueOf(required))
            .replace("%percentage%", percentage)
            .replace("%status%", status == null ? "" : status);
    }
}
