package dev.socs.check.impl;

import dev.socs.check.AbstractCheck;
import dev.socs.check.CheckType;
import dev.socs.check.line.LineOfSightVerifier;
import dev.socs.check.punish.PunishmentService;
import dev.socs.check.violation.ViolationTracker;
import dev.socs.config.AntiHookerSettings;
import dev.socs.config.CheckSettings;
import dev.socs.config.SoCSConfiguration;
import dev.socs.exempt.ExemptionService;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.List;

public final class AntiHookerCheck extends AbstractCheck {

    private final LineOfSightVerifier verifier;

    public AntiHookerCheck(SoCSConfiguration configuration,
                           ViolationTracker violations,
                           PunishmentService punishments,
                           ExemptionService exemptions,
                           LineOfSightVerifier verifier) {
        super(CheckType.ANTI_HOOKER, configuration, violations, punishments, exemptions);
        this.verifier = verifier;
    }

    @Override
    protected CheckSettings baseSettings() {
        return configuration().antiHooker().base();
    }

    public void inspectOpen(Player player, List<Location> blocks) {
        if (blocks.isEmpty() || !shouldRun(player)) {
            return;
        }
        AntiHookerSettings settings = configuration().antiHooker();
        LineOfSightVerifier.Result result =
                verifier.verify(player, blocks, settings.maxReach(), settings.checkLineOfSight(), settings.maxAimAngle());
        switch (result.visibility()) {
            case OUT_OF_REACH -> flag(player, String.format(
                    "opened a container %.1f blocks away (max %.1f)", result.distance(), settings.maxReach()));
            case OCCLUDED -> flag(player, "opened a container through blocks / without looking at it");
            case VISIBLE -> {
                // Legitimate open, nothing to do.
            }
        }
    }
}
