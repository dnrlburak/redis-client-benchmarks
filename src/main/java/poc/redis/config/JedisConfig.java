package poc.redis.config;

import org.apache.commons.pool2.impl.GenericObjectPoolConfig;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.jedis.JedisClientConfiguration;
import org.springframework.data.redis.connection.jedis.JedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.util.StringUtils;

/**
 * Ikinci client. Jedis senkrondur ve her thread icin ayri bagalanti ister,
 * bu yuzden pool opsiyonel degil zorunludur.
 */
@Configuration
public class JedisConfig {

    @Bean(destroyMethod = "destroy")
    public JedisConnectionFactory jedisConnectionFactory(PocRedisProperties props) {
        RedisStandaloneConfiguration standalone = new RedisStandaloneConfiguration();
        standalone.setHostName(props.getHost());
        standalone.setPort(props.getPort());
        standalone.setDatabase(props.getDatabase());
        if (StringUtils.hasText(props.getPassword())) {
            standalone.setPassword(props.getPassword());
        }

        GenericObjectPoolConfig<Object> poolConfig = new GenericObjectPoolConfig<>();
        poolConfig.setMaxTotal(props.getPool().getMaxActive());
        poolConfig.setMaxIdle(props.getPool().getMaxIdle());
        poolConfig.setMinIdle(props.getPool().getMinIdle());
        poolConfig.setMaxWait(props.getPool().getMaxWait());

        JedisClientConfiguration clientConfig = JedisClientConfiguration.builder()
                .usePooling().poolConfig(poolConfig)
                .and()
                .connectTimeout(props.getTimeout())
                .readTimeout(props.getTimeout())
                .build();

        return new JedisConnectionFactory(standalone, clientConfig);
    }

    @Bean("jedisRedisTemplate")
    public RedisTemplate<String, Object> jedisRedisTemplate(
            JedisConnectionFactory jedisConnectionFactory,
            RedisSerializer<String> keySerializer,
            RedisSerializer<Object> valueSerializer) {
        return LettuceConfig.build(jedisConnectionFactory, keySerializer, valueSerializer);
    }
}
