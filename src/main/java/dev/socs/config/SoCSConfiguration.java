package dev.socs.config;

import org.bukkit.configuration.file.FileConfiguration;

import java.util.List;

public final class SoCSConfiguration {

    private volatile long graceMillis;
    private volatile ChestStealerSettings chestStealer;
    private volatile AutoStealSettings autoSteal;
    private volatile StealerPatternSettings stealerPatterns;
    private volatile AntiHookerSettings antiHooker;
    private volatile CheckSettings invalidRotation;
    private volatile HRPatternSettings hrPattern;

    public SoCSConfiguration(FileConfiguration config) {
        load(config);
    }

    public void load(FileConfiguration config) {
        graceMillis = config.getLong("settings.grace-period-millis", 1500L);

        chestStealer = new ChestStealerSettings(
                readBase(config, "checks.chest-stealer"),
                config.getLong("checks.chest-stealer.min-open-to-take-millis", 100L));

        autoSteal = new AutoStealSettings(
                readBase(config, "checks.auto-steal"),
                config.getLong("checks.auto-steal.fast-interval-millis", 25L),
                config.getInt("checks.auto-steal.max-fast-streak", 4),
                config.getLong("checks.auto-steal.window-millis", 1000L),
                config.getInt("checks.auto-steal.max-items-in-window", 12),
                config.getBoolean("checks.auto-steal.ignore-same-type", true),
                config.getBoolean("checks.auto-steal.ignore-repeated-slots", true));

        stealerPatterns = readStealerPatterns(config);

        antiHooker = new AntiHookerSettings(
                readBase(config, "checks.anti-hooker"),
                config.getDouble("checks.anti-hooker.max-reach", 6.0D),
                config.getBoolean("checks.anti-hooker.check-line-of-sight", true),
                config.getDouble("checks.anti-hooker.max-aim-angle", 50.0D));

        invalidRotation = readBase(config, "checks.invalid-rotation");

        hrPattern = new HRPatternSettings(
                readBase(config, "checks.hr-pattern"),
                config.getDouble("checks.hr-pattern.max-distance-to-cheat", 2.0D));
    }

    private StealerPatternSettings readStealerPatterns(FileConfiguration config) {
        String root = "checks.stealer-patterns";
        return new StealerPatternSettings(
                readBase(config, root),
                config.getBoolean(root + ".ignore-same-type", true),
                config.getBoolean(root + ".ignore-repeated-slots", true),
                new StealerPatternSettings.ConstantInterval(
                        config.getBoolean(root + ".constant-interval.enabled", true),
                        config.getInt(root + ".constant-interval.min-takes", 6),
                        config.getLong(root + ".constant-interval.max-jitter-millis", 8L),
                        config.getLong(root + ".constant-interval.max-mean-interval-millis", 25L)),
                new StealerPatternSettings.SequentialSlots(
                        config.getBoolean(root + ".sequential-slots.enabled", true),
                        config.getInt(root + ".sequential-slots.min-run", 6),
                        config.getLong(root + ".sequential-slots.max-interval-millis", 25L)),
                new StealerPatternSettings.UniformAction(
                        config.getBoolean(root + ".uniform-action.enabled", true),
                        config.getInt(root + ".uniform-action.min-run", 8),
                        config.getLong(root + ".uniform-action.max-interval-millis", 25L)),
                new StealerPatternSettings.SameTickBurst(
                        config.getBoolean(root + ".same-tick-burst.enabled", true),
                        config.getInt(root + ".same-tick-burst.max-per-tick", 5)),
                new StealerPatternSettings.OpeningBurst(
                        config.getBoolean(root + ".opening-burst.enabled", true),
                        config.getLong(root + ".opening-burst.within-millis", 400L),
                        config.getInt(root + ".opening-burst.min-items", 6)));
    }

    private CheckSettings readBase(FileConfiguration config, String path) {
        return new CheckSettings(
                config.getBoolean(path + ".enabled", true),
                config.getBoolean(path + ".alert", true),
                config.getInt(path + ".vl-threshold", 3),
                config.getBoolean(path + ".kick", false),
                List.copyOf(config.getStringList(path + ".punish-commands")));
    }

    public long graceMillis() {
        return graceMillis;
    }

    public ChestStealerSettings chestStealer() {
        return chestStealer;
    }

    public AutoStealSettings autoSteal() {
        return autoSteal;
    }

    public StealerPatternSettings stealerPatterns() {
        return stealerPatterns;
    }

    public AntiHookerSettings antiHooker() {
        return antiHooker;
    }

    public CheckSettings invalidRotation() {
        return invalidRotation;
    }

    public HRPatternSettings hrPattern() {
        return hrPattern;
    }
}
