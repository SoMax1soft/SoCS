package dev.socs.check.impl;

import dev.socs.check.AbstractCheck;
import dev.socs.check.CheckType;
import dev.socs.check.punish.PunishmentService;
import dev.socs.check.violation.ViolationTracker;
import dev.socs.config.AutoStealSettings;
import dev.socs.config.CheckSettings;
import dev.socs.config.SoCSConfiguration;
import dev.socs.container.ContainerSession;
import dev.socs.container.Take;
import dev.socs.exempt.ExemptionService;
import org.bukkit.entity.Player;

import java.util.List;

public final class AutoStealCheck extends AbstractCheck {

    public AutoStealCheck(SoCSConfiguration configuration,
                          ViolationTracker violations,
                          PunishmentService punishments,
                          ExemptionService exemptions) {
        super(CheckType.AUTO_STEAL, configuration, violations, punishments, exemptions);
    }

    @Override
    protected CheckSettings baseSettings() {
        return configuration().autoSteal().base();
    }

    public void inspectTake(Player player, ContainerSession session, long nowMillis) {
        AutoStealSettings settings = configuration().autoSteal();
        List<Take> history = session.history();
        int size = history.size();
        long interval = size >= 2 ? nowMillis - history.get(size - 2).timeMillis() : -1L;
        // Counting distinct slots makes "throw the whole chest out" (a sweep across
        // many slots) trip the window, while rapid same-slot vanilla events do not.
        int windowCount = settings.ignoreRepeatedSlots()
                ? session.distinctSlotsWithin(settings.windowMillis(), nowMillis)
                : session.takesWithin(settings.windowMillis(), nowMillis);
        long sinceOpen = nowMillis - session.openTimeMillis();

        reportVerbose(player, settings, session.totalTakes(), interval, sinceOpen, windowCount);

        if (!shouldRun(player)) {
            return;
        }

        if (windowCount == settings.maxItemsInWindow() + 1) {
            if (!(settings.ignoreSameType() && session.sameTypeWithin(settings.windowMillis(), nowMillis))) {
                flag(player, "pulled " + windowCount + " items within " + settings.windowMillis() + "ms");
            }
            return;
        }

        int streak = trailingFastStreak(history, settings.fastIntervalMillis());
        if (streak == settings.maxFastStreak()
                && !(settings.ignoreSameType() && session.sameTypeInLast(streak))
                && !(settings.ignoreRepeatedSlots() && session.distinctSlotsInLast(streak) < streak)) {
            flag(player, "extracted " + streak + " items at <=" + settings.fastIntervalMillis() + "ms intervals");
        }
    }

    private int trailingFastStreak(List<Take> history, long maxIntervalMillis) {
        int streak = 1;
        for (int i = history.size() - 1; i >= 1; i--) {
            if (history.get(i).timeMillis() - history.get(i - 1).timeMillis() <= maxIntervalMillis) {
                streak++;
            } else {
                break;
            }
        }
        return streak;
    }

    private void reportVerbose(Player player, AutoStealSettings settings, int totalTakes,
                               long interval, long sinceOpen, int windowCount) {
        String intervalPart = interval < 0L ? "first take" : "+" + interval + "ms";
        debug(player.getName() + " take #" + totalTakes + " | " + intervalPart
                + " | " + sinceOpen + "ms after open | " + windowCount + " in " + settings.windowMillis() + "ms");
    }
}
