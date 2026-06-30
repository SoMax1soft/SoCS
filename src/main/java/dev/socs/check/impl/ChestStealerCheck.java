package dev.socs.check.impl;

import dev.socs.check.AbstractCheck;
import dev.socs.check.CheckType;
import dev.socs.check.punish.PunishmentService;
import dev.socs.check.violation.ViolationTracker;
import dev.socs.config.CheckSettings;
import dev.socs.config.SoCSConfiguration;
import dev.socs.container.ContainerSession;
import dev.socs.exempt.ExemptionService;
import org.bukkit.entity.Player;

public final class ChestStealerCheck extends AbstractCheck {

    public ChestStealerCheck(SoCSConfiguration configuration,
                             ViolationTracker violations,
                             PunishmentService punishments,
                             ExemptionService exemptions) {
        super(CheckType.CHEST_STEALER, configuration, violations, punishments, exemptions);
    }

    @Override
    protected CheckSettings baseSettings() {
        return configuration().chestStealer().base();
    }

    public void inspectTake(Player player, ContainerSession session, long nowMillis) {
        if (session.isFirstTakeHandled()) {
            return;
        }
        session.markFirstTakeHandled();
        if (!shouldRun(player)) {
            return;
        }
        long delta = nowMillis - session.openTimeMillis();
        long minimum = configuration().chestStealer().minOpenToTakeMillis();
        if (delta < minimum) {
            flag(player, "took an item " + delta + "ms after opening (min " + minimum + "ms)");
        }
    }
}
