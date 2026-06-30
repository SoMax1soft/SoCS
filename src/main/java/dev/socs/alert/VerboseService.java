package dev.socs.alert;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class VerboseService {

    private final Set<UUID> verbose = ConcurrentHashMap.newKeySet();

    public boolean toggle(UUID playerId) {
        if (verbose.remove(playerId)) {
            return false;
        }
        verbose.add(playerId);
        return true;
    }

    public boolean isVerbose(UUID playerId) {
        return verbose.contains(playerId);
    }

    public boolean hasObservers() {
        return !verbose.isEmpty();
    }

    public void clear(UUID playerId) {
        verbose.remove(playerId);
    }

    public void clearAll() {
        verbose.clear();
    }
}
