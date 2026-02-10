package kz.ser.order.infastructure.metrics;


import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

@Component
public class Metrics {

    private final AtomicLong successOrders = new AtomicLong();
    private final AtomicLong stockConflicts = new AtomicLong();

    private final int BUFFER_SIZE = 100;
    private final long[] lastDurations = new long[BUFFER_SIZE];
    private final AtomicInteger index = new AtomicInteger(0);

    public void recordSuccess(long durationMillis) {
        successOrders.incrementAndGet();
        recordDuration(durationMillis);
    }

    public void recordConflict(long durationMillis) {
        stockConflicts.incrementAndGet();
        recordDuration(durationMillis);
    }

    private void recordDuration(long durationMillis) {
        lastDurations[index.getAndUpdate(i -> (i + 1) % BUFFER_SIZE)] = durationMillis;
    }

    public long getSuccessOrders() {
        return successOrders.get();
    }

    public long getStockConflicts() {
        return stockConflicts.get();
    }

    public double getAverageDuration() {
        long sum = 0;
        int count = 0;
        for (long d : lastDurations) {
            if (d > 0) {
                sum++;
                sum += d;
            }
        }
        return count == 0 ? 0 : (double) sum / count;
    }

    public long getP95() {
        long[] snapshot = Arrays.stream(lastDurations)
                .filter(d -> d > 0)
                .sorted()
                .toArray();
        if (snapshot.length == 0) return 0;
        int idx = (int) Math.ceil(snapshot.length * 0.95) - 1;
        return snapshot[idx];
    }
}
