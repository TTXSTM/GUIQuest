package dev.lussuria.quests.data;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class PlayerQuestData {
    private final UUID uuid;
    private final Map<String, Integer> progress;
    private final Set<String> completed;
    private String activeQuestId;

    public PlayerQuestData(UUID uuid) {
        this(uuid, new HashMap<>(), new HashSet<>(), null);
    }

    public PlayerQuestData(UUID uuid, Map<String, Integer> progress, Set<String> completed, String activeQuestId) {
        this.uuid = uuid;
        this.progress = progress == null ? new HashMap<>() : new HashMap<>(progress);
        this.completed = completed == null ? new HashSet<>() : new HashSet<>(completed);
        this.activeQuestId = activeQuestId;
    }

    public UUID getUuid() {
        return uuid;
    }

    public synchronized int getProgress(String questId) {
        return progress.getOrDefault(questId, 0);
    }

    public synchronized Map<String, Integer> getProgressSnapshot() {
        return Collections.unmodifiableMap(new HashMap<>(progress));
    }

    public synchronized Set<String> getCompletedSnapshot() {
        return Collections.unmodifiableSet(new HashSet<>(completed));
    }

    public synchronized boolean isCompleted(String questId) {
        return completed.contains(questId);
    }

    public synchronized void setProgress(String questId, int value) {
        progress.put(questId, Math.max(0, value));
    }

    public synchronized int incrementProgress(String questId, int delta) {
        int current = progress.getOrDefault(questId, 0);
        int next = Math.max(0, current + delta);
        progress.put(questId, next);
        return next;
    }

    public synchronized void markCompleted(String questId) {
        completed.add(questId);
    }

    public synchronized void resetQuest(String questId) {
        progress.remove(questId);
        completed.remove(questId);
        if (questId != null && questId.equals(activeQuestId)) {
            activeQuestId = null;
        }
    }

    public synchronized String getActiveQuestId() {
        return activeQuestId;
    }

    public synchronized void setActiveQuestId(String activeQuestId) {
        this.activeQuestId = activeQuestId;
    }
}
