package poc.redis.benchmark;

import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;

/**
 * ONEMLI KAVRAMSAL NOT (README'de de aciklandi):
 * Burada olculen, Redis SUNUCUSUNUN belleği/CPU'su DEGIL, benchmark'i
 * calistiran JVM'in (yani client kutuphanesinin - Jedis/Lettuce/Redisson)
 * kendi bellek ve CPU tuketimidir. Uc client de ayni Redis sunucusuna
 * yaziyor, sunucu tarafinda veri (encoding'e bagli olarak) benzer sekilde
 * saklanacaktir. Asil farklilasan, her kutuphanenin bu veriyi hazirlamak/
 * gondermek/parse etmek icin JVM tarafinda harcadigi kaynaktir - bizim
 * asil merak ettigimiz de bu.
 *
 * processCpuTime, process CPU LOAD degil process CPU TIME kullanir (nanosaniye
 * cinsinden toplam CPU suresi) - bu, tum JVM thread'lerini kapsar. Bu onemli:
 * Lettuce ve Redisson, cagiran thread disinda kendi Netty event-loop
 * thread'lerini de kullanir; sadece "o an cagiran thread'in CPU suresi"ni
 * olcseydik (ThreadMXBean.getCurrentThreadCpuTime gibi), bu thread'lerdeki
 * gercek isi kacirmis olurduk. Process-wide olcum, uc client icin de adil
 * bir karsilastirma saglar.
 */
public final class ResourceMonitor {

    private static final MemoryMXBean MEMORY_BEAN = ManagementFactory.getMemoryMXBean();
    private static final com.sun.management.OperatingSystemMXBean OS_BEAN =
            (com.sun.management.OperatingSystemMXBean) ManagementFactory.getOperatingSystemMXBean();

    private ResourceMonitor() {
    }

    public record Snapshot(long heapUsedBytes, long processCpuTimeNanos, long wallNanos) {
    }

    /**
     * Olcumden once bir GC onerisi (System.gc()) ve kisa bir bekleme yapiyoruz.
     * Bu, JVM'e zorunlu bir komut degildir (sadece bir "oneridir"), ama
     * pratikte olcumler arasindaki gurultuyu (rastgele GC'lerin araya girmesini)
     * azaltmaya yardimci olur. Tamamen gurultusuz olcum icin JFR/async-profiler
     * gibi araclar daha uygundur; bu POC'ta pratik bir denge tercih edildi.
     */
    public static Snapshot snapshot() {
        System.gc();
        sleepQuietly(300);
        long heapUsed = MEMORY_BEAN.getHeapMemoryUsage().getUsed();
        long cpuTime = OS_BEAN.getProcessCpuTime();
        return new Snapshot(heapUsed, cpuTime, System.nanoTime());
    }

    private static void sleepQuietly(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
