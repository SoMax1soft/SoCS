package dev.socs.check.steal;

import dev.socs.container.ContainerSession;
import dev.socs.container.Take;

import java.util.List;

public interface StealPattern {

    String name();

    boolean isEnabled();

    String detect(ContainerSession session, long nowMillis);

    static double meanInterval(List<Take> history, int count) {
        int intervals = count - 1;
        if (intervals < 1 || history.size() < count) {
            return Double.MAX_VALUE;
        }
        int start = history.size() - count;
        long sum = 0;
        for (int i = 0; i < intervals; i++) {
            sum += history.get(start + i + 1).timeMillis() - history.get(start + i).timeMillis();
        }
        return (double) sum / intervals;
    }

    static double intervalJitter(List<Take> history, int count) {
        int intervals = count - 1;
        if (intervals < 1 || history.size() < count) {
            return Double.MAX_VALUE;
        }
        int start = history.size() - count;
        long sum = 0;
        long[] values = new long[intervals];
        for (int i = 0; i < intervals; i++) {
            long interval = history.get(start + i + 1).timeMillis() - history.get(start + i).timeMillis();
            values[i] = interval;
            sum += interval;
        }
        double mean = (double) sum / intervals;
        double varianceSum = 0;
        for (long value : values) {
            double diff = value - mean;
            varianceSum += diff * diff;
        }
        return Math.sqrt(varianceSum / intervals);
    }
}
