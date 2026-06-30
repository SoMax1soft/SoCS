package dev.socs.heuristic;

import dev.socs.container.ContainerSession;
import dev.socs.container.Take;
import org.bukkit.Material;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public record SessionFeatures(long openToFirstTakeMs,
                              int takeCount,
                              int distinctSlots,
                              int distinctMaterials,
                              long durationMs,
                              double meanIntervalMs,
                              double jitterMs,
                              long minIntervalMs,
                              long maxIntervalMs,
                              double itemsPerSecond,
                              int maxTakesPerTick,
                              double monotonicRatio) {

    public static final String[] COLUMNS = {
            "openToFirstTakeMs", "takeCount", "distinctSlots", "distinctMaterials", "durationMs",
            "meanIntervalMs", "jitterMs", "minIntervalMs", "maxIntervalMs", "itemsPerSecond",
            "maxTakesPerTick", "monotonicRatio"
    };

    public double[] toVector() {
        return new double[]{
                openToFirstTakeMs, takeCount, distinctSlots, distinctMaterials, durationMs,
                meanIntervalMs, jitterMs, minIntervalMs, maxIntervalMs, itemsPerSecond,
                maxTakesPerTick, monotonicRatio
        };
    }

    public String toCsvRow() {
        double[] values = toVector();
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < values.length; i++) {
            if (i > 0) {
                builder.append(',');
            }
            builder.append(format(values[i]));
        }
        return builder.toString();
    }

    public static String csvHeader() {
        return String.join(",", COLUMNS);
    }

    public static SessionFeatures from(ContainerSession session, long closeMillis) {
        List<Take> takes = session.history();
        long open = session.openTimeMillis();
        int count = takes.size();
        long firstTake = count > 0 ? takes.get(0).timeMillis() : open;
        long duration = Math.max(1L, closeMillis - open);

        long min = Long.MAX_VALUE;
        long max = 0L;
        long sum = 0L;
        int intervals = 0;
        for (int i = 1; i < count; i++) {
            long gap = takes.get(i).timeMillis() - takes.get(i - 1).timeMillis();
            sum += gap;
            min = Math.min(min, gap);
            max = Math.max(max, gap);
            intervals++;
        }
        double mean = intervals > 0 ? (double) sum / intervals : 0.0D;
        double variance = 0.0D;
        for (int i = 1; i < count; i++) {
            double diff = (takes.get(i).timeMillis() - takes.get(i - 1).timeMillis()) - mean;
            variance += diff * diff;
        }
        double jitter = intervals > 0 ? Math.sqrt(variance / intervals) : 0.0D;
        if (min == Long.MAX_VALUE) {
            min = 0L;
        }

        Set<Integer> slots = new HashSet<>();
        Set<Material> materials = new HashSet<>();
        Map<Long, Integer> tickBuckets = new HashMap<>();
        int maxPerTick = 0;
        int increasing = 0;
        for (int i = 0; i < count; i++) {
            Take take = takes.get(i);
            slots.add(take.slot());
            materials.add(take.material());
            int inTick = tickBuckets.merge(take.timeMillis() / 50L, 1, Integer::sum);
            maxPerTick = Math.max(maxPerTick, inTick);
            if (i > 0 && take.slot() > takes.get(i - 1).slot()) {
                increasing++;
            }
        }
        double itemsPerSecond = count / (duration / 1000.0D);
        double monotonic = intervals > 0 ? (double) increasing / intervals : 0.0D;

        return new SessionFeatures(firstTake - open, count, slots.size(), materials.size(), duration,
                mean, jitter, min, max, itemsPerSecond, maxPerTick, monotonic);
    }

    private static String format(double value) {
        if (value == Math.floor(value) && !Double.isInfinite(value)) {
            return Long.toString((long) value);
        }
        return String.format(Locale.ROOT, "%.2f", value);
    }
}
