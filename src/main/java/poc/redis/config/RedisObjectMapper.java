package poc.redis.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

/**
 * RedissonConfig'in JsonJacksonCodec icin ihtiyac duydugu ObjectMapper'i saran
 * kucuk bir bean. Ileride tarih formati, null handling gibi ozel Jackson
 * ayarlari gerekirse burasi tek degisiklik noktasi olur.
 */
@Component
public class RedisObjectMapper {

    private final ObjectMapper mapper = new ObjectMapper();

    public ObjectMapper mapper() {
        return mapper;
    }
}
