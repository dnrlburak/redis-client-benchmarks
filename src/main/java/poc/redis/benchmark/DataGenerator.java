package poc.redis.benchmark;

import java.util.Random;

/**
 * Benchmark'ta kullanilacak test verisini uretir. Sabit bir seed kullaniyoruz
 * ki her calistirmada (Jedis/Lettuce/Redisson icin) BIREBIR AYNI veri
 * uretilsin - aksi halde farkli byte icerikleri (ornegin bazi client'larin
 * sikistirma/optimizasyon yapip yapmadigi gibi kenar durumlar) sonuclari
 * adil olmayan sekilde etkileyebilirdi.
 */
public final class DataGenerator {

    private DataGenerator() {
    }

    public static byte[] randomBytes(int sizeBytes, long seed) {
        byte[] data = new byte[sizeBytes];
        new Random(seed).nextBytes(data);
        return data;
    }
}
