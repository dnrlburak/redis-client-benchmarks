package poc.redis.benchmark;

import org.redisson.api.RBucket;
import org.redisson.api.RMap;
import org.redisson.api.RedissonClient;

import java.util.HashMap;
import java.util.Map;

/**
 * Redisson uses its own distributed object API rather than RedisTemplate:
 * RBucket for byte-array values and RMap for hashes.
 */
public class RedissonOps implements RedisOps {

    private final RedissonClient client;

    public RedissonOps(RedissonClient client) {
        this.client = client;
    }

    @Override
    public String clientName() {
        return "Redisson";
    }

    @Override
    public void setLargeValues(String keyPrefix, int count, byte[] value) {
        for (int i = 0; i < count; i++) {
            RBucket<byte[]> bucket = client.getBucket(keyPrefix + i);
            bucket.set(value);
        }
    }

    @Override
    public void getLargeValues(String keyPrefix, int count) {
        for (int i = 0; i < count; i++) {
            RBucket<byte[]> bucket = client.getBucket(keyPrefix + i);
            bucket.get();
        }
    }

    @Override
    public void setManyKeys(String keyPrefix, int count, byte[] value) {
        for (int i = 0; i < count; i++) {
            RBucket<byte[]> bucket = client.getBucket(keyPrefix + i);
            bucket.set(value);
        }
    }

    @Override
    public void getManyKeys(String keyPrefix, int count) {
        for (int i = 0; i < count; i++) {
            RBucket<byte[]> bucket = client.getBucket(keyPrefix + i);
            bucket.get();
        }
    }

    @Override
    public void hashBulkInsert(String key, int fieldCount, byte[] fieldValue) {
        RMap<String, byte[]> map = client.getMap(key);
        Map<String, byte[]> batch = new HashMap<>();
        for (int i = 0; i < fieldCount; i++) {
            batch.put("field" + i, fieldValue);
        }
        map.putAll(batch);
    }

    @Override
    public void hashBulkRead(String key) {
        RMap<String, byte[]> map = client.getMap(key);
        map.readAllMap();
    }

    @Override
    public void flushAll() {
        client.getKeys().flushdb();
    }
}
