package dev.socs.container;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class ContainerSessionStore {

    private final Map<UUID, ContainerSession> sessions = new ConcurrentHashMap<>();

    public void open(ContainerSession session) {
        sessions.put(session.playerId(), session);
    }

    public ContainerSession get(UUID playerId) {
        return sessions.get(playerId);
    }

    public void remove(UUID playerId) {
        sessions.remove(playerId);
    }

    public void clear() {
        sessions.clear();
    }
}
