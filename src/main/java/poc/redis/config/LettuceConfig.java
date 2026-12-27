package poc.redis.config;

import io.lettuce.core.ClientOptions;
import io.lettuce.core.TimeoutOptions;
import org.apache.commons.pool2.impl.GenericObjectPoolConfig;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceClientConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.connection.lettuce.LettucePoolingClientConfiguration;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.util.StringUtils;

/**
 * Kendi RedisConnectionFactory bean'lerimizi tanimladigimiz an
 * Boot'un RedisAutoConfiguration'i geri ceker (@ConditionalOnMissingBean).
 * Bu yuzden hem Lettuce hem Jedis'i elle kuruyoruz, Lettuce @Primary.
 */
@Configuration
@EnableConfigurationProperties(PocRedisProperties.class)
public class LettuceConfig {

    @Bean(destroyMethod = "destroy")
    @Primary
    public LettuceConnectionFactory lettuceConnectionFactory(PocRedisProperties props) {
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

// Lettuce'ta normal komutlar TEK paylasilan bagalantida multiplex edilir;
// performans icin pool GEREKMEZ.
//
// Pool yalnizca "dedicated connection" gerektiren isler icindir:
//   MULTI/EXEC, WATCH, BLPOP/BRPOP/XREAD BLOCK, SUBSCRIBE, SELECT.
// Bunlar bagalanti state'i degistirir; paylasilan bagalantida calistirilamaz.
//
// Pool OLMADAN da calisirlar, ama StandaloneConnectionProvider her seferinde
// YENI TCP bagalantisi acip kapatir (handshake + AUTH maliyeti).
// Pool VARSA ayni bagalantilar borrow/return edilir.
        LettuceClientConfiguration clientConfig = LettucePoolingClientConfiguration.builder()
                .poolConfig(poolConfig)
                .clientOptions(ClientOptions.builder()
                        .autoReconnect(true)
                        .requestQueueSize(10_000)
                        .disconnectedBehavior(ClientOptions.DisconnectedBehavior.REJECT_COMMANDS)
                        // XREAD BLOCK 2s < commandTimeout: aksi halde RedisCommandTimeoutException
                        .timeoutOptions(TimeoutOptions.enabled(props.getTimeout()))
                        .build())
                .commandTimeout(props.getTimeout())   // yml'da poc.redis.timeout: 10s onerilir
                .build();

        return new LettuceConnectionFactory(standalone, clientConfig);
    }

    @Bean("lettuceRedisTemplate")
    public RedisTemplate<String, Object> lettuceRedisTemplate(
            LettuceConnectionFactory lettuceConnectionFactory,
            RedisSerializer<String> keySerializer,
            RedisSerializer<Object> valueSerializer) {
        return build(lettuceConnectionFactory, keySerializer, valueSerializer);
    }

    @Bean
    public StringRedisTemplate stringRedisTemplate(LettuceConnectionFactory lettuceConnectionFactory) {
        return new StringRedisTemplate(lettuceConnectionFactory);
    }

    static RedisTemplate<String, Object> build(
            org.springframework.data.redis.connection.RedisConnectionFactory cf,
            RedisSerializer<String> keySerializer,
            RedisSerializer<Object> valueSerializer) {

        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(cf);
        template.setKeySerializer(keySerializer);
        template.setHashKeySerializer(keySerializer);
        template.setValueSerializer(valueSerializer);
        template.setHashValueSerializer(valueSerializer);
        template.setDefaultSerializer(valueSerializer);
        // Transaction denemek istersen ac; actiktan sonra pool zorunlu hale gelir.
        template.setEnableTransactionSupport(false);
        template.afterPropertiesSet();
        return template;
    }
}
