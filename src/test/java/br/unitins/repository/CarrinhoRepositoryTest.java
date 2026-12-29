package br.unitins.repository;

import io.quarkus.redis.datasource.RedisDataSource;
import io.quarkus.redis.datasource.hash.HashCommands;
import io.quarkus.redis.datasource.keys.KeyCommands;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CarrinhoRepositoryTest {

    @InjectMocks
    CarrinhoRepository repository;

    @Mock
    RedisDataSource redisDataSource;

    @Mock
    HashCommands<String, String, Integer> hashCommands;

    @Mock
    KeyCommands<String> keyCommands;

    @BeforeEach
    void setup() {
        lenient().when(redisDataSource.hash(String.class, String.class, Integer.class)).thenReturn(hashCommands);
        lenient().when(redisDataSource.key(String.class)).thenReturn(keyCommands);
    }

    @Test
    void putItem_deveSalvarNoHashERenovarTtlDe30Dias() {
        repository.putItem("kc-joao", 10L, 3);

        verify(hashCommands).hset("carrinho:kc-joao", "10", 3);
        verify(keyCommands).expire("carrinho:kc-joao", CarrinhoRepository.TTL);
    }

    @Test
    void findItens_deveConverterChavesNumericasEIgnorarInvalidas() {
        Map<String, Integer> raw = new LinkedHashMap<>();
        raw.put("1", 2);
        raw.put("2", 5);
        raw.put("invalido", 1);
        raw.put("3", 0);
        when(hashCommands.hgetall("carrinho:kc-joao")).thenReturn(raw);

        Map<Long, Integer> itens = repository.findItens("kc-joao");

        assertEquals(Map.of(1L, 2, 2L, 5), itens);
    }

    @Test
    void getQuantidade_deveRetornarZeroQuandoAusente() {
        when(hashCommands.hget("carrinho:kc-joao", "99")).thenReturn(null);
        when(hashCommands.hget("carrinho:kc-joao", "1")).thenReturn(4);

        assertEquals(0, repository.getQuantidade("kc-joao", 99L));
        assertEquals(4, repository.getQuantidade("kc-joao", 1L));
    }

    @Test
    void removeItem_deveRenovarTtlApenasQuandoRestaremItens() {
        when(hashCommands.hlen("carrinho:kc-joao")).thenReturn(1L);
        repository.removeItem("kc-joao", 1L);
        verify(hashCommands).hdel("carrinho:kc-joao", "1");
        verify(keyCommands).expire("carrinho:kc-joao", CarrinhoRepository.TTL);

        when(hashCommands.hlen("carrinho:kc-maria")).thenReturn(0L);
        repository.removeItem("kc-maria", 2L);
        verify(hashCommands).hdel("carrinho:kc-maria", "2");
        verify(keyCommands, never()).expire("carrinho:kc-maria", CarrinhoRepository.TTL);
    }

    @Test
    void clear_deveDeletarChaveDoUsuario() {
        repository.clear("kc-joao");

        verify(keyCommands).del("carrinho:kc-joao");
    }
}
