package poc.redis.benchmark;

import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.util.HashMap;
import java.util.Map;

/**
 * Hem Jedis hem Lettuce icin AYNI sinif kullanilir - cunku RedisTemplate
 * API'si client'tan tamamen bagimsizdir (Spring Data Redis'in sagladigi
 * soyutlamanin tam da amaci budur, bkz. daha once konustugumuz config
 * dosyalari). Hangi client oldugu, constructor'a hangi RedisTemplate'in
 * (jedisRedisTemplate mi, lettuceRedisTemplate mi) verildigiyle belirlenir.
 */
public class RedisTemplateOps implements RedisOps {

    private final String clientName;
    private final RedisTemplate<String, Object> template;

    public RedisTemplateOps(String clientName, RedisTemplate<String, Object> template) {
        this.clientName = clientName;
        this.template = template;
    }

    @Override
    public String clientName() {
        return clientName;
    }

    @Override
    public void setLargeValues(String keyPrefix, int count, byte[] value) {
        ValueOperations<String, Object> ops = template.opsForValue();
        for (int i = 0; i < count; i++) {
            ops.set(keyPrefix + i, value);
        }
    }

    @Override
    public void getLargeValues(String keyPrefix, int count) {
        ValueOperations<String, Object> ops = template.opsForValue();
        for (int i = 0; i < count; i++) {
            ops.get(keyPrefix + i);
        }
    }

    @Override
    public void setManyKeys(String keyPrefix, int count, byte[] value) {
        ValueOperations<String, Object> ops = template.opsForValue();
        for (int i = 0; i < count; i++) {
            ops.set(keyPrefix + i, value);
        }
    }

    @Override
    public void getManyKeys(String keyPrefix, int count) {
        ValueOperations<String, Object> ops = template.opsForValue();
        for (int i = 0; i < count; i++) {
            ops.get(keyPrefix + i);
        }
    }

    @Override
    public void hashBulkInsert(String key, int fieldCount, byte[] fieldValue) {
        HashOperations<String, Object, Object> ops = template.opsForHash();
        Map<Object, Object> batch = new HashMap<>();
        for (int i = 0; i < fieldCount; i++) {
            batch.put("field" + i, fieldValue);
        }
        ops.putAll(key, batch);
    }

    @Override
    public void hashBulkRead(String key) {
        template.opsForHash().entries(key);
    }

    @Override
    public void flushAll() {
        RedisConnection connection = template.getConnectionFactory().getConnection();
        try {
            connection.flushDb();
        } finally {
            connection.close();
        }
    }
}
