package dev.socs.check.steal;

import dev.socs.config.SoCSConfiguration;
import dev.socs.config.StealerPatternSettings;
import dev.socs.container.ContainerSession;

public final class SameTickBurstPattern implements StealPattern {

    private static final long TICK_MILLIS = 50L;

    private final SoCSConfiguration configuration;

    public SameTickBurstPattern(SoCSConfiguration configuration) {
        this.configuration = configuration;
    }

    @Override
    public String name() {
        return "SameTickBurst";
    }

    @Override
    public boolean isEnabled() {
        return configuration.stealerPatterns().sameTickBurst().enabled();
    }

    @Override
    public String detect(ContainerSession session, long nowMillis) {
        StealerPatternSettings.SameTickBurst settings = configuration.stealerPatterns().sameTickBurst();
        int inTick = session.takesWithin(TICK_MILLIS, nowMillis);
        if (inTick > settings.maxPerTick()) {
            return inTick + " takes within one tick (>" + settings.maxPerTick() + ")";
        }
        return null;
    }
}
