package dev.socs.packet;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class RotationTracker {

    public record Rotation(float yaw, float pitch) {
    }

    private final Map<UUID, Rotation> latest = new ConcurrentHashMap<>();

    public void update(UUID playerId, float yaw, float pitch) {
        latest.put(playerId, new Rotation(yaw, pitch));
    }

    public Rotation get(UUID playerId) {
        return latest.get(playerId);
    }

    public void clear(UUID playerId) {
        latest.remove(playerId);
    }

    public void clearAll() {
        latest.clear();
    }
}
