package poc.redis;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.data.redis.RedisAutoConfiguration;
import org.springframework.context.ConfigurableApplicationContext;

/**
 * Bu bir web uygulamasi degil, tek seferlik calisip cikan bir CLI benchmark'i.
 * RedisAutoConfiguration'i disarida birakiyoruz cunku kendi LettuceConfig /
 * JedisConfig / RedissonConfig bean'lerimizi elle tanimliyoruz (bkz. o dosyalardaki
 * javadoc: "kendi RedisConnectionFactory bean'lerimizi tanimladigimiz an
 * Boot'un RedisAutoConfiguration'i geri ceker" - bu satir zaten otomatik
 * gerceklesir, exclude burada sadece niyetimizi acikca belirtmek icin).
 */
@SpringBootApplication(exclude = RedisAutoConfiguration.class)
public class RedisBenchmarkApplication {

    public static void main(String[] args) {
        ConfigurableApplicationContext context = SpringApplication.run(RedisBenchmarkApplication.class, args);
        // BenchmarkRunner (CommandLineRunner) isini bitirince, context'i kapatip
        // JVM'in Netty/Redisson thread'leri yuzunden asilı kalmasini onluyoruz.
        int exitCode = SpringApplication.exit(context, () -> 0);
        System.exit(exitCode);
    }
}
