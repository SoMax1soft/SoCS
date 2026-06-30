package dev.socs.check.steal;

import dev.socs.config.SoCSConfiguration;
import dev.socs.config.StealerPatternSettings;
import dev.socs.container.ContainerSession;

public final class OpeningBurstPattern implements StealPattern {

    private final SoCSConfiguration configuration;

    public OpeningBurstPattern(SoCSConfiguration configuration) {
        this.configuration = configuration;
    }

    @Override
    public String name() {
        return "OpeningBurst";
    }

    @Override
    public boolean isEnabled() {
        return configuration.stealerPatterns().openingBurst().enabled();
    }

    @Override
    public String detect(ContainerSession session, long nowMillis) {
        StealerPatternSettings.OpeningBurst settings = configuration.stealerPatterns().openingBurst();
        long sinceOpen = nowMillis - session.openTimeMillis();
        if (session.totalTakes() >= settings.minItems() && sinceOpen <= settings.withinMillis()) {
            return session.totalTakes() + " items within " + sinceOpen + "ms of opening";
        }
        return null;
    }
}
