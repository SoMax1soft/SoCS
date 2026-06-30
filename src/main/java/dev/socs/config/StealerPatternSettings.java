package dev.socs.config;

public record StealerPatternSettings(CheckSettings base,
                                     boolean ignoreSameType,
                                     boolean ignoreRepeatedSlots,
                                     ConstantInterval constantInterval,
                                     SequentialSlots sequentialSlots,
                                     UniformAction uniformAction,
                                     SameTickBurst sameTickBurst,
                                     OpeningBurst openingBurst) {

    public record ConstantInterval(boolean enabled, int minTakes, long maxJitterMillis, long maxMeanIntervalMillis) {
    }

    public record SequentialSlots(boolean enabled, int minRun, long maxIntervalMillis) {
    }

    public record UniformAction(boolean enabled, int minRun, long maxIntervalMillis) {
    }

    public record SameTickBurst(boolean enabled, int maxPerTick) {
    }

    public record OpeningBurst(boolean enabled, long withinMillis, int minItems) {
    }
}
