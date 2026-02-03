package dev.lussuria.quests.data;

import com.mongodb.client.model.Filters;
import com.mongodb.client.model.ReplaceOptions;
import com.mongodb.reactivestreams.client.MongoCollection;
import org.bson.Document;

import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public final class MongoQuestRepository {
    private final MongoCollection<Document> collection;

    public MongoQuestRepository(MongoCollection<Document> collection) {
        this.collection = collection;
    }

    public CompletableFuture<PlayerQuestData> load(UUID uuid) {
        return MongoFutures.first(collection.find(Filters.eq("uuid", uuid.toString())).first())
            .thenApply(document -> document == null ? new PlayerQuestData(uuid) : fromDocument(document));
    }

    public CompletableFuture<Void> save(PlayerQuestData data) {
        Document document = toDocument(data);
        return MongoFutures.complete(collection.replaceOne(Filters.eq("uuid", data.getUuid().toString()), document, new ReplaceOptions().upsert(true)));
    }

    private PlayerQuestData fromDocument(Document document) {
        UUID uuid = UUID.fromString(document.getString("uuid"));
        @SuppressWarnings("unchecked")
        Map<String, Integer> progress = (Map<String, Integer>) document.get("progress", Map.class);
        @SuppressWarnings("unchecked")
        Object completedRaw = document.get("completed");
        Set<String> completed;
        if (completedRaw instanceof Set<?>) {
            completed = (Set<String>) completedRaw;
        } else if (completedRaw instanceof java.util.Collection<?>) {
            completed = new java.util.HashSet<>();
            for (Object entry : (java.util.Collection<?>) completedRaw) {
                if (entry != null) {
                    completed.add(String.valueOf(entry));
                }
            }
        } else {
            completed = java.util.Collections.emptySet();
        }
        String active = document.getString("active");
        return new PlayerQuestData(uuid, progress, completed, active);
    }

    private Document toDocument(PlayerQuestData data) {
        Document document = new Document("uuid", data.getUuid().toString());
        document.append("progress", data.getProgressSnapshot());
        document.append("completed", data.getCompletedSnapshot());
        document.append("active", data.getActiveQuestId());
        return document;
    }
}
