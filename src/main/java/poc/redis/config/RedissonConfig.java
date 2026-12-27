package poc.redis.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.redisson.Redisson;
import org.redisson.api.RedissonClient;
import org.redisson.client.codec.Codec;
import org.redisson.client.codec.StringCodec;
import org.redisson.codec.JsonJacksonCodec;
import org.redisson.codec.SerializationCodec;
import org.redisson.config.Config;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.StringUtils;

/**
 * Redisson'in kendi codec katmani vardir, Spring'inkinden ayridir.
 * yml'daki serializer secimini buraya da yansitiyoruz ki uc provider
 * ayni sartlarda karsilastirilabilsin.
 */
@Configuration
public class RedissonConfig {

    @Bean(destroyMethod = "shutdown")
    public RedissonClient redissonClient(PocRedisProperties props,
                                         RedisObjectMapper redisObjectMapper) {
        Config config = new Config();
        config.setCodec(codec(props, redisObjectMapper.mapper()));
        config.useSingleServer()
                .setAddress(props.redisUrl())
                .setDatabase(props.getDatabase())
                .setPassword(StringUtils.hasText(props.getPassword()) ? props.getPassword() : null)
                .setTimeout((int) props.getTimeout().toMillis())
                .setConnectionMinimumIdleSize(props.getPool().getMinIdle())
                .setConnectionPoolSize(props.getPool().getMaxActive());
        return Redisson.create(config);
    }

    private Codec codec(PocRedisProperties props, ObjectMapper mapper) {
        return switch (props.getSerializer()) {
            case STRING -> new StringCodec();
            case JDK -> new SerializationCodec();
            // Smile/CBOR/MsgPack mapper'lari da JsonJacksonCodec'e verilebilir:
            // codec sadece mapper'in byte uretmesini bekler.
            default -> new JsonJacksonCodec(mapper);
        };
    }
}
