package dev.socs.check;

import dev.socs.check.punish.PunishmentService;
import dev.socs.check.violation.ViolationTracker;
import dev.socs.config.CheckSettings;
import dev.socs.config.SoCSConfiguration;
import dev.socs.exempt.ExemptionService;
import org.bukkit.entity.Player;

public abstract class AbstractCheck {

    private final CheckType type;
    private final SoCSConfiguration configuration;
    private final ViolationTracker violations;
    private final PunishmentService punishments;
    private final ExemptionService exemptions;

    protected AbstractCheck(CheckType type,
                            SoCSConfiguration configuration,
                            ViolationTracker violations,
                            PunishmentService punishments,
                            ExemptionService exemptions) {
        this.type = type;
        this.configuration = configuration;
        this.violations = violations;
        this.punishments = punishments;
        this.exemptions = exemptions;
    }

    protected abstract CheckSettings baseSettings();

    protected SoCSConfiguration configuration() {
        return configuration;
    }

    public boolean isEnabled() {
        return baseSettings().enabled();
    }

    protected boolean shouldRun(Player player) {
        return baseSettings().enabled() && !exemptions.isExempt(player);
    }

    protected void debug(String message) {
        punishments.debug(message);
    }

    protected void flag(Player player, String details) {
        CheckSettings settings = baseSettings();
        int violationLevel = violations.increment(player.getUniqueId(), type);
        punishments.handle(player, type, violationLevel, details, settings);
        if (violationLevel >= settings.vlThreshold()) {
            violations.reset(player.getUniqueId(), type);
        }
    }
}
