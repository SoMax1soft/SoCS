package dev.socs.check.steal;

import dev.socs.config.SoCSConfiguration;
import dev.socs.config.StealerPatternSettings;
import dev.socs.container.ContainerSession;
import dev.socs.container.Take;

import java.util.List;

public final class UniformActionPattern implements StealPattern {

    private final SoCSConfiguration configuration;

    public UniformActionPattern(SoCSConfiguration configuration) {
        this.configuration = configuration;
    }

    @Override
    public String name() {
        return "UniformAction";
    }

    @Override
    public boolean isEnabled() {
        return configuration.stealerPatterns().uniformAction().enabled();
    }

    @Override
    public String detect(ContainerSession session, long nowMillis) {
        StealerPatternSettings.UniformAction settings = configuration.stealerPatterns().uniformAction();
        List<Take> history = session.history();
        int run = settings.minRun();
        if (history.size() < run) {
            return null;
        }
        int start = history.size() - run;
        String action = history.get(start).action().name();
        for (int i = start + 1; i < history.size(); i++) {
            if (!history.get(i).action().name().equals(action)) {
                return null;
            }
            if (history.get(i).timeMillis() - history.get(i - 1).timeMillis() > settings.maxIntervalMillis()) {
                return null;
            }
        }
        return String.format("%d identical %s actions at <=%dms", run, action, settings.maxIntervalMillis());
    }
}
