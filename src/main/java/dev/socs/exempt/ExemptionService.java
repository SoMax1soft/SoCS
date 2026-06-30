package dev.socs.exempt;

import dev.socs.config.SoCSConfiguration;
import org.bukkit.entity.Player;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class ExemptionService {

    private static final String BYPASS_PERMISSION = "socs.bypass";

    private final SoCSConfiguration configuration;
    private final Map<UUID, Long> exemptUntil = new ConcurrentHashMap<>();

    public ExemptionService(SoCSConfiguration configuration) {
        this.configuration = configuration;
    }

    public void grantGrace(UUID playerId) {
        exemptUntil.put(playerId, System.currentTimeMillis() + configuration.graceMillis());
    }

    public boolean isExempt(Player player) {
        if (player.hasPermission(BYPASS_PERMISSION)) {
            return true;
        }
        Long until = exemptUntil.get(player.getUniqueId());
        return until != null && until > System.currentTimeMillis();
    }

    public void clear(UUID playerId) {
        exemptUntil.remove(playerId);
    }

    public void clearAll() {
        exemptUntil.clear();
    }
}
