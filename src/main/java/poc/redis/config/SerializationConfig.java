package poc.redis.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

/**
 * LettuceConfig ve JedisConfig, RedisTemplate kurarken disaridan bir
 * keySerializer/valueSerializer bean'i bekliyor (bkz. o dosyalardaki
 * parametre listeleri). Bu sinif o bean'leri sagliyor.
 *
 * Benchmark'ta degerleri hep byte[] olarak uretip gonderiyoruz (bkz.
 * DataGenerator). Bu yuzden value serializer'i "oldugu gibi gec" (identity)
 * davranan RedisSerializer.byteArray() ile ayarliyoruz - boylece JSON/JDK gibi
 * ek serialization maliyeti benchmark sonucuna karismiyor, sadece client
 * kutuphanesinin (Jedis/Lettuce) kendi CPU/memory davranisini olcmus oluyoruz.
 *
 * Redisson tarafinda ise codec secimi hala poc.redis.serializer (STRING/JDK/JSON)
 * degerine gore RedissonConfig icinde yapiliyor - istersen orayi da byte[]
 * gecisine (org.redisson.client.codec.ByteArrayCodec) esitleyip tam adil bir
 * karsilastirma yapabilirsin; varsayilan olarak JDK birakildi.
 */
@Configuration
public class SerializationConfig {

    @Bean
    public RedisSerializer<String> keySerializer() {
        return new StringRedisSerializer();
    }

    @Bean
    @SuppressWarnings({"unchecked", "rawtypes"})
    public RedisSerializer<Object> valueSerializer() {
        return (RedisSerializer<Object>) (RedisSerializer) RedisSerializer.byteArray();
    }
}
