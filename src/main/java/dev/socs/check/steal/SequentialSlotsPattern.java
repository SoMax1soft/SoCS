package dev.socs.check.steal;

import dev.socs.config.SoCSConfiguration;
import dev.socs.config.StealerPatternSettings;
import dev.socs.container.ContainerSession;
import dev.socs.container.Take;

import java.util.List;

public final class SequentialSlotsPattern implements StealPattern {

    private final SoCSConfiguration configuration;

    public SequentialSlotsPattern(SoCSConfiguration configuration) {
        this.configuration = configuration;
    }

    @Override
    public String name() {
        return "SequentialSlots";
    }

    @Override
    public boolean isEnabled() {
        return configuration.stealerPatterns().sequentialSlots().enabled();
    }

    @Override
    public String detect(ContainerSession session, long nowMillis) {
        StealerPatternSettings.SequentialSlots settings = configuration.stealerPatterns().sequentialSlots();
        List<Take> history = session.history();
        int run = settings.minRun();
        if (history.size() < run) {
            return null;
        }
        int start = history.size() - run;
        boolean increasing = true;
        boolean decreasing = true;
        for (int i = start + 1; i < history.size(); i++) {
            Take previous = history.get(i - 1);
            Take current = history.get(i);
            if (current.timeMillis() - previous.timeMillis() > settings.maxIntervalMillis()) {
                return null;
            }
            if (current.slot() <= previous.slot()) {
                increasing = false;
            }
            if (current.slot() >= previous.slot()) {
                decreasing = false;
            }
        }
        if (!increasing && !decreasing) {
            return null;
        }
        return String.format("%d takes in slot order %d..%d, each <=%dms",
                run, history.get(start).slot(), history.get(history.size() - 1).slot(), settings.maxIntervalMillis());
    }
}
