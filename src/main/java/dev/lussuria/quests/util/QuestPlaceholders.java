package dev.lussuria.quests.util;

public final class QuestPlaceholders {
    private static final int BAR_LENGTH = 10;

    private QuestPlaceholders() {
    }

    public static String apply(String input, int progress, int required, String status) {
        if (input == null) {
            return null;
        }
        int safeRequired = Math.max(1, required);
        double ratio = Math.min(1D, progress / (double) safeRequired);
        int filled = (int) Math.round(ratio * BAR_LENGTH);
        if (filled < 0) {
            filled = 0;
        } else if (filled > BAR_LENGTH) {
            filled = BAR_LENGTH;
        }
        StringBuilder bar = new StringBuilder();
        for (int i = 0; i < BAR_LENGTH; i++) {
            bar.append(i < filled ? "■" : "□");
        }
        return input
            .replace("%progress%", String.valueOf(progress))
            .replace("%required%", String.valueOf(required))
            .replace("%percentage%", bar.toString())
            .replace("%status%", status == null ? "" : status);
    }
}
