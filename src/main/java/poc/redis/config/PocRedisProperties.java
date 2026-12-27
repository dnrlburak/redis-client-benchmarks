package poc.redis.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

/**
 * application.yml'daki poc.redis.* altini Java nesnesine baglar.
 * Uc config sinifi da (Lettuce/Jedis/Redisson) bu sinifi ortak kaynak olarak kullanir.
 */
@ConfigurationProperties(prefix = "poc.redis")
public class PocRedisProperties {

    private String host = "localhost";
    private int port = 6379;
    private int database = 0;
    private String password;
    private Duration timeout = Duration.ofSeconds(10);
    private SerializerType serializer = SerializerType.JDK;
    private final Pool pool = new Pool();

    public enum SerializerType {
        STRING, JDK, JSON
    }

    /** Redisson'un useSingleServer().setAddress(...) metoduna verilecek URL formati. */
    public String redisUrl() {
        return "redis://" + host + ":" + port;
    }

    public String getHost() {
        return host;
    }

    public void setHost(String host) {
        this.host = host;
    }

    public int getPort() {
        return port;
    }

    public void setPort(int port) {
        this.port = port;
    }

    public int getDatabase() {
        return database;
    }

    public void setDatabase(int database) {
        this.database = database;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Duration getTimeout() {
        return timeout;
    }

    public void setTimeout(Duration timeout) {
        this.timeout = timeout;
    }

    public SerializerType getSerializer() {
        return serializer;
    }

    public void setSerializer(SerializerType serializer) {
        this.serializer = serializer;
    }

    public Pool getPool() {
        return pool;
    }

    public static class Pool {
        private int maxActive = 32;
        private int maxIdle = 16;
        private int minIdle = 4;
        private Duration maxWait = Duration.ofSeconds(5);

        public int getMaxActive() {
            return maxActive;
        }

        public void setMaxActive(int maxActive) {
            this.maxActive = maxActive;
        }

        public int getMaxIdle() {
            return maxIdle;
        }

        public void setMaxIdle(int maxIdle) {
            this.maxIdle = maxIdle;
        }

        public int getMinIdle() {
            return minIdle;
        }

        public void setMinIdle(int minIdle) {
            this.minIdle = minIdle;
        }

        public Duration getMaxWait() {
            return maxWait;
        }

        public void setMaxWait(Duration maxWait) {
            this.maxWait = maxWait;
        }
    }
}
