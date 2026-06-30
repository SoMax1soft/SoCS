package dev.socs.container;

import org.bukkit.Location;
import org.bukkit.Material;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public final class ContainerSession {

    private static final int MAX_HISTORY = 64;

    private final UUID playerId;
    private final long openTimeMillis;
    private final List<Location> blockLocations;
    private final List<Take> history = new ArrayList<>();

    private boolean firstTakeHandled;
    private int totalTakes;
    private long lastPatternFlagMillis;

    public ContainerSession(UUID playerId, long openTimeMillis, List<Location> blockLocations) {
        this.playerId = playerId;
        this.openTimeMillis = openTimeMillis;
        this.blockLocations = List.copyOf(blockLocations);
    }

    public UUID playerId() {
        return playerId;
    }

    public long openTimeMillis() {
        return openTimeMillis;
    }

    public List<Location> blockLocations() {
        return blockLocations;
    }

    public boolean isFirstTakeHandled() {
        return firstTakeHandled;
    }

    public void markFirstTakeHandled() {
        this.firstTakeHandled = true;
    }

    public int totalTakes() {
        return totalTakes;
    }

    public List<Take> history() {
        return Collections.unmodifiableList(history);
    }

    public void recordTake(Take take) {
        history.add(take);
        if (history.size() > MAX_HISTORY) {
            history.remove(0);
        }
        totalTakes++;
    }

    public int takesWithin(long windowMillis, long nowMillis) {
        long cutoff = nowMillis - windowMillis;
        int count = 0;
        for (int i = history.size() - 1; i >= 0; i--) {
            if (history.get(i).timeMillis() >= cutoff) {
                count++;
            } else {
                break;
            }
        }
        return count;
    }

    public int distinctSlotsWithin(long windowMillis, long nowMillis) {
        long cutoff = nowMillis - windowMillis;
        Set<Integer> slots = new HashSet<>();
        for (int i = history.size() - 1; i >= 0; i--) {
            Take take = history.get(i);
            if (take.timeMillis() < cutoff) {
                break;
            }
            slots.add(take.slot());
        }
        return slots.size();
    }

    public int distinctSlotsInLast(int count) {
        int size = history.size();
        Set<Integer> slots = new HashSet<>();
        for (int i = Math.max(0, size - count); i < size; i++) {
            slots.add(history.get(i).slot());
        }
        return slots.size();
    }

    public boolean sameTypeWithin(long windowMillis, long nowMillis) {
        long cutoff = nowMillis - windowMillis;
        Material material = null;
        boolean any = false;
        for (int i = history.size() - 1; i >= 0; i--) {
            Take take = history.get(i);
            if (take.timeMillis() < cutoff) {
                break;
            }
            if (!any) {
                material = take.material();
                any = true;
            } else if (take.material() != material) {
                return false;
            }
        }
        return any;
    }

    public boolean sameTypeInLast(int count) {
        int size = history.size();
        if (count <= 1 || size < count) {
            return false;
        }
        Material material = history.get(size - count).material();
        for (int i = size - count + 1; i < size; i++) {
            if (history.get(i).material() != material) {
                return false;
            }
        }
        return true;
    }

    public long lastPatternFlagMillis() {
        return lastPatternFlagMillis;
    }

    public void setLastPatternFlagMillis(long lastPatternFlagMillis) {
        this.lastPatternFlagMillis = lastPatternFlagMillis;
    }
}
