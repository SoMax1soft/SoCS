package dev.socs.check.steal;

import dev.socs.config.SoCSConfiguration;
import dev.socs.config.StealerPatternSettings;
import dev.socs.container.ContainerSession;
import dev.socs.container.Take;

import java.util.List;

public final class ConstantIntervalPattern implements StealPattern {

    private final SoCSConfiguration configuration;

    public ConstantIntervalPattern(SoCSConfiguration configuration) {
        this.configuration = configuration;
    }

    @Override
    public String name() {
        return "ConstantInterval";
    }

    @Override
    public boolean isEnabled() {
        return configuration.stealerPatterns().constantInterval().enabled();
    }

    @Override
    public String detect(ContainerSession session, long nowMillis) {
        StealerPatternSettings.ConstantInterval settings = configuration.stealerPatterns().constantInterval();
        List<Take> history = session.history();
        if (history.size() < settings.minTakes()) {
            return null;
        }
        double jitter = StealPattern.intervalJitter(history, settings.minTakes());
        if (jitter > settings.maxJitterMillis()) {
            return null;
        }
        // Tick-locked human input (holding a key, fast clicking) is metronomic at
        // ~50ms. Only a constant rhythm faster than one action per tick is a macro.
        double mean = StealPattern.meanInterval(history, settings.minTakes());
        if (mean > settings.maxMeanIntervalMillis()) {
            return null;
        }
        return String.format("%d takes at ~%.0fms, jitter %.1fms", settings.minTakes(), mean, jitter);
    }
}
