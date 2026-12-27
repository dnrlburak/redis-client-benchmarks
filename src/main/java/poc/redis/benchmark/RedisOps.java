package poc.redis.benchmark;

/**
 * Uc client'in de (Jedis, Lettuce, Redisson) uygulayacagi ortak islem seti.
 * Boylece BenchmarkRunner, hangi client'la calistigini bilmeden ayni
 * senaryolari calistirabiliyor.
 */
public interface RedisOps {

    String clientName();

    /** Az sayida ama BUYUK boyutlu deger yazar (ornek: 500 x 100KB). */
    void setLargeValues(String keyPrefix, int count, byte[] value);

    void getLargeValues(String keyPrefix, int count);

    /** Cok sayida ama KUCUK boyutlu key yazar (throughput/pool davranisini gormek icin). */
    void setManyKeys(String keyPrefix, int count, byte[] value);

    void getManyKeys(String keyPrefix, int count);

    /** Tek bir key altinda cok sayida field iceren buyuk bir Hash olusturur. */
    void hashBulkInsert(String key, int fieldCount, byte[] fieldValue);

    void hashBulkRead(String key);

    /** Test verilerini temizler, bir sonraki senaryo/client icin sunucuyu sifirlar. */
    void flushAll();
}
