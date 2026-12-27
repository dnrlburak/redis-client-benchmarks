package poc.redis.benchmark;

public record BenchmarkResult(
        String client,
        String scenario,
        int operationCount,
        long memoryDeltaBytes,
        long cpuTimeDeltaNanos,
        long wallTimeDeltaNanos
) {

    public double memoryDeltaMb() {
        return memoryDeltaBytes / (1024.0 * 1024.0);
    }

    public double cpuTimeMs() {
        return cpuTimeDeltaNanos / 1_000_000.0;
    }

    public double wallTimeMs() {
        return wallTimeDeltaNanos / 1_000_000.0;
    }

    public double opsPerSecond() {
        double wallSeconds = wallTimeDeltaNanos / 1_000_000_000.0;
        return wallSeconds > 0 ? operationCount / wallSeconds : 0;
    }

    public String toCsvRow() {
        return String.join(",",
                client,
                scenario,
                String.valueOf(operationCount),
                String.format("%.2f", memoryDeltaMb()),
                String.format("%.2f", cpuTimeMs()),
                String.format("%.2f", wallTimeMs()),
                String.format("%.1f", opsPerSecond())
        );
    }

    public static String csvHeader() {
        return "client,scenario,operation_count,memory_delta_mb,cpu_time_ms,wall_time_ms,ops_per_sec";
    }
}
