package dev.socs.config;

public record AutoStealSettings(CheckSettings base,
                                long fastIntervalMillis,
                                int maxFastStreak,
                                long windowMillis,
                                int maxItemsInWindow,
                                boolean ignoreSameType,
                                boolean ignoreRepeatedSlots) {
}
