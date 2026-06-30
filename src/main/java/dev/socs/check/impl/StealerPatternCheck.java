package dev.socs.check.impl;

import dev.socs.check.AbstractCheck;
import dev.socs.check.CheckType;
import dev.socs.check.punish.PunishmentService;
import dev.socs.check.steal.ConstantIntervalPattern;
import dev.socs.check.steal.OpeningBurstPattern;
import dev.socs.check.steal.SameTickBurstPattern;
import dev.socs.check.steal.SequentialSlotsPattern;
import dev.socs.check.steal.StealPattern;
import dev.socs.check.steal.UniformActionPattern;
import dev.socs.check.violation.ViolationTracker;
import dev.socs.config.CheckSettings;
import dev.socs.config.SoCSConfiguration;
import dev.socs.container.ContainerSession;
import dev.socs.exempt.ExemptionService;
import org.bukkit.entity.Player;

import java.util.List;

public final class StealerPatternCheck extends AbstractCheck {

    private static final long FLAG_COOLDOWN_MILLIS = 500L;
    private static final long SAME_TYPE_WINDOW_MILLIS = 1500L;

    private final List<StealPattern> patterns;

    public StealerPatternCheck(SoCSConfiguration configuration,
                               ViolationTracker violations,
                               PunishmentService punishments,
                               ExemptionService exemptions) {
        super(CheckType.STEALER_PATTERN, configuration, violations, punishments, exemptions);
        this.patterns = List.of(
                new ConstantIntervalPattern(configuration),
                new SequentialSlotsPattern(configuration),
                new UniformActionPattern(configuration),
                new SameTickBurstPattern(configuration),
                new OpeningBurstPattern(configuration));
    }

    @Override
    protected CheckSettings baseSettings() {
        return configuration().stealerPatterns().base();
    }

    public void inspectTake(Player player, ContainerSession session, long nowMillis) {
        if (!shouldRun(player)) {
            return;
        }
        // A same-type burst is a normal "gather all of one block" gesture, not a sweep.
        if (configuration().stealerPatterns().ignoreSameType()
                && session.sameTypeWithin(SAME_TYPE_WINDOW_MILLIS, nowMillis)) {
            return;
        }
        // Rapid repeated clicks on a single slot are a vanilla quirk, not a sweep.
        if (configuration().stealerPatterns().ignoreRepeatedSlots()
                && session.distinctSlotsWithin(SAME_TYPE_WINDOW_MILLIS, nowMillis) <= 1) {
            return;
        }
        if (nowMillis - session.lastPatternFlagMillis() < FLAG_COOLDOWN_MILLIS) {
            return;
        }
        for (StealPattern pattern : patterns) {
            if (!pattern.isEnabled()) {
                continue;
            }
            String detail = pattern.detect(session, nowMillis);
            if (detail != null) {
                session.setLastPatternFlagMillis(nowMillis);
                flag(player, pattern.name() + " - " + detail);
                return;
            }
        }
    }
}
