package dev.socs.check.impl;

import dev.socs.check.AbstractCheck;
import dev.socs.check.CheckType;
import dev.socs.check.punish.PunishmentService;
import dev.socs.check.violation.ViolationTracker;
import dev.socs.config.CheckSettings;
import dev.socs.config.SoCSConfiguration;
import dev.socs.exempt.ExemptionService;
import org.bukkit.entity.Player;

public final class InvalidRotationCheck extends AbstractCheck {

    public InvalidRotationCheck(SoCSConfiguration configuration,
                                ViolationTracker violations,
                                PunishmentService punishments,
                                ExemptionService exemptions) {
        super(CheckType.INVALID_ROTATION, configuration, violations, punishments, exemptions);
    }

    @Override
    protected CheckSettings baseSettings() {
        return configuration().invalidRotation();
    }

    public boolean isInvalid(float yaw, float pitch) {
        if (!Float.isFinite(yaw) || !Float.isFinite(pitch)) {
            return true;
        }
        return pitch < -90.0F || pitch > 90.0F;
    }

    public void inspect(Player player, float yaw, float pitch) {
        if (!shouldRun(player) || !isInvalid(yaw, pitch)) {
            return;
        }
        flag(player, String.format("impossible rotation (yaw=%.1f, pitch=%.1f)", yaw, pitch));
    }
}
