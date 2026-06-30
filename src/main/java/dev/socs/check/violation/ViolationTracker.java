package dev.socs.check.violation;

import dev.socs.check.CheckType;

import java.util.EnumMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class ViolationTracker {

    private final Map<UUID, Map<CheckType, Integer>> violations = new ConcurrentHashMap<>();

    public int increment(UUID playerId, CheckType type) {
        Map<CheckType, Integer> perCheck = violations.computeIfAbsent(playerId, key -> new EnumMap<>(CheckType.class));
        int level = perCheck.getOrDefault(type, 0) + 1;
        perCheck.put(type, level);
        return level;
    }

    public void reset(UUID playerId, CheckType type) {
        Map<CheckType, Integer> perCheck = violations.get(playerId);
        if (perCheck != null) {
            perCheck.remove(type);
            if (perCheck.isEmpty()) {
                violations.remove(playerId);
            }
        }
    }

    public Map<CheckType, Integer> snapshot(UUID playerId) {
        Map<CheckType, Integer> perCheck = violations.get(playerId);
        return perCheck == null ? Map.of() : Map.copyOf(perCheck);
    }

    public void clear(UUID playerId) {
        violations.remove(playerId);
    }

    public void clearAll() {
        violations.clear();
    }
}
