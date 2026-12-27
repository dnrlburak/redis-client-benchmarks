package poc.redis.benchmark;

import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.CommandLineRunner;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Benchmark'in ana akisi:
 *   her client icin -> [warmup] -> [buyuk deger SET/GET] -> [cok sayida kucuk key SET/GET] -> [buyuk hash HSET/HGETALL]
 * her senaryodan once/sonra ResourceMonitor ile bellek+CPU olculur, aradaki fark kaydedilir.
 */
@Component
public class BenchmarkRunner implements CommandLineRunner {

    // Test parametreleri - "buyuk veri" istegini karsilamak icin kasitli olarak
    // yuksek tutuldu. Kendi makinende cok uzun surerse bu sabitleri kucult.
    private static final int LARGE_VALUE_COUNT = 500;
    private static final int LARGE_VALUE_SIZE_BYTES = 100 * 1024; // 100 KB -> toplam ~50 MB
    private static final int MANY_KEYS_COUNT = 20_000;
    private static final int SMALL_VALUE_SIZE_BYTES = 200;
    private static final int HASH_FIELD_COUNT = 10_000;
    private static final int HASH_FIELD_VALUE_SIZE = 200;

    private final RedisOps jedisOps;
    private final RedisOps lettuceOps;
    private final RedisOps redissonOps;

    public BenchmarkRunner(
            @Qualifier("jedisRedisTemplate") RedisTemplate<String, Object> jedisTemplate,
            @Qualifier("lettuceRedisTemplate") RedisTemplate<String, Object> lettuceTemplate,
            RedissonClient redissonClient) {
        this.jedisOps = new RedisTemplateOps("Jedis", jedisTemplate);
        this.lettuceOps = new RedisTemplateOps("Lettuce", lettuceTemplate);
        this.redissonOps = new RedissonOps(redissonClient);
    }

    @Override
    public void run(String... args) {
        List<RedisOps> clients = List.of(jedisOps, lettuceOps, redissonOps);
        List<BenchmarkResult> allResults = new ArrayList<>();

        System.out.println("=== Redis Client Benchmark (Jedis / Lettuce / Redisson) ===");
        System.out.println("Buyuk deger: " + LARGE_VALUE_COUNT + " adet x " + (LARGE_VALUE_SIZE_BYTES / 1024) + " KB");
        System.out.println("Cok sayida key: " + MANY_KEYS_COUNT + " adet x " + SMALL_VALUE_SIZE_BYTES + " byte");
        System.out.println("Buyuk hash: " + HASH_FIELD_COUNT + " alan x " + HASH_FIELD_VALUE_SIZE + " byte");
        System.out.println();

        for (RedisOps ops : clients) {
            System.out.println("--- " + ops.clientName() + " isiniyor (warmup, olculmuyor) ---");
            warmup(ops);

            byte[] largeValue = DataGenerator.randomBytes(LARGE_VALUE_SIZE_BYTES, 42);
            allResults.add(runScenario(ops, "SET buyuk deger", LARGE_VALUE_COUNT,
                    () -> ops.setLargeValues("bench:large:", LARGE_VALUE_COUNT, largeValue)));

            allResults.add(runScenario(ops, "GET buyuk deger", LARGE_VALUE_COUNT,
                    () -> ops.getLargeValues("bench:large:", LARGE_VALUE_COUNT)));

            ops.flushAll();

            byte[] smallValue = DataGenerator.randomBytes(SMALL_VALUE_SIZE_BYTES, 7);
            allResults.add(runScenario(ops, "SET cok key", MANY_KEYS_COUNT,
                    () -> ops.setManyKeys("bench:many:", MANY_KEYS_COUNT, smallValue)));

            allResults.add(runScenario(ops, "GET cok key", MANY_KEYS_COUNT,
                    () -> ops.getManyKeys("bench:many:", MANY_KEYS_COUNT)));

            ops.flushAll();

            byte[] fieldValue = DataGenerator.randomBytes(HASH_FIELD_VALUE_SIZE, 99);
            allResults.add(runScenario(ops, "HSET buyuk hash", HASH_FIELD_COUNT,
                    () -> ops.hashBulkInsert("bench:hash", HASH_FIELD_COUNT, fieldValue)));

            allResults.add(runScenario(ops, "HGETALL buyuk hash", 1,
                    () -> ops.hashBulkRead("bench:hash")));

            ops.flushAll();
            System.out.println();
        }

        printSummaryTable(allResults);
        writeCsv(allResults);
    }

    /**
     * JIT derleyicisinin isinmasi ve baglanti havuzunun (pool) gercekten
     * kurulmasi icin kucuk bir on-yukleme turu. Bu turun sonuclari olcume
     * dahil edilmez - aksi halde ilk client hep dezavantajli cikardi
     * (JIT henuz "sicak" olmadigi icin), bu da karsilastirmayi adaletsiz yapardi.
     */
    private void warmup(RedisOps ops) {
        ops.setManyKeys("bench:warmup:", 500, DataGenerator.randomBytes(100, 1));
        ops.getManyKeys("bench:warmup:", 500);
        ops.flushAll();
    }

    private BenchmarkResult runScenario(RedisOps ops, String scenario, int opCount, Runnable action) {
        ResourceMonitor.Snapshot before = ResourceMonitor.snapshot();
        action.run();
        ResourceMonitor.Snapshot after = ResourceMonitor.snapshot();

        BenchmarkResult result = new BenchmarkResult(
                ops.clientName(),
                scenario,
                opCount,
                after.heapUsedBytes() - before.heapUsedBytes(),
                after.processCpuTimeNanos() - before.processCpuTimeNanos(),
                after.wallNanos() - before.wallNanos()
        );

        System.out.printf("%-10s %-18s mem: %8.2f MB  cpu: %8.2f ms  wall: %8.2f ms  ops/s: %10.1f%n",
                result.client(), result.scenario(), result.memoryDeltaMb(),
                result.cpuTimeMs(), result.wallTimeMs(), result.opsPerSecond());

        return result;
    }

    private void printSummaryTable(List<BenchmarkResult> results) {
        System.out.println();
        System.out.println("=== Ozet Tablo ===");
        System.out.printf("%-10s %-18s %10s %10s %10s %12s%n",
                "Client", "Senaryo", "Mem(MB)", "CPU(ms)", "Wall(ms)", "Ops/sec");
        for (BenchmarkResult r : results) {
            System.out.printf("%-10s %-18s %10.2f %10.2f %10.2f %12.1f%n",
                    r.client(), r.scenario(), r.memoryDeltaMb(), r.cpuTimeMs(), r.wallTimeMs(), r.opsPerSecond());
        }
    }

    private void writeCsv(List<BenchmarkResult> results) {
        Path outputPath = Path.of("benchmark-results.csv");
        try (FileWriter writer = new FileWriter(outputPath.toFile())) {
            writer.write(BenchmarkResult.csvHeader());
            writer.write("\n");
            for (BenchmarkResult r : results) {
                writer.write(r.toCsvRow());
                writer.write("\n");
            }
            System.out.println();
            System.out.println("Sonuclar CSV'ye yazildi: " + outputPath.toAbsolutePath());
        } catch (IOException e) {
            System.err.println("CSV yazilamadi: " + e.getMessage());
        }
    }
}
