package br.unitins.repository;

import io.quarkus.redis.datasource.RedisDataSource;
import io.quarkus.redis.datasource.hash.HashCommands;
import io.quarkus.redis.datasource.keys.KeyCommands;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;

@ApplicationScoped
public class CarrinhoRepository {

    public static final String KEY_PREFIX = "carrinho:";
    public static final Duration TTL = Duration.ofDays(30);

    @Inject
    RedisDataSource redisDataSource;

    private HashCommands<String, String, Integer> hashCommands() {
        return redisDataSource.hash(String.class, String.class, Integer.class);
    }

    private KeyCommands<String> keyCommands() {
        return redisDataSource.key(String.class);
    }

    private String key(String keycloakId) {
        return KEY_PREFIX + keycloakId;
    }

    public Map<Long, Integer> findItens(String keycloakId) {
        Map<String, Integer> raw = hashCommands().hgetall(key(keycloakId));
        Map<Long, Integer> result = new LinkedHashMap<>();
        if (raw == null || raw.isEmpty()) {
            return result;
        }
        for (Map.Entry<String, Integer> entry : raw.entrySet()) {
            if (entry.getKey() != null && entry.getValue() != null && entry.getValue() > 0) {
                try {
                    result.put(Long.valueOf(entry.getKey()), entry.getValue());
                } catch (NumberFormatException ignored) {
                    // Ignora chaves malformadas no hash
                }
            }
        }
        return result;
    }

    public int getQuantidade(String keycloakId, Long edicaoId) {
        Integer quantidade = hashCommands().hget(key(keycloakId), String.valueOf(edicaoId));
        return quantidade != null ? quantidade : 0;
    }

    public void putItem(String keycloakId, Long edicaoId, int quantidade) {
        String redisKey = key(keycloakId);
        hashCommands().hset(redisKey, String.valueOf(edicaoId), quantidade);
        keyCommands().expire(redisKey, TTL);
    }

    public void removeItem(String keycloakId, Long edicaoId) {
        String redisKey = key(keycloakId);
        hashCommands().hdel(redisKey, String.valueOf(edicaoId));
        if (hashCommands().hlen(redisKey) > 0) {
            keyCommands().expire(redisKey, TTL);
        }
    }

    public void clear(String keycloakId) {
        keyCommands().del(key(keycloakId));
    }
}
