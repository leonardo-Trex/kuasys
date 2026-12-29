package br.unitins.service;

import br.unitins.converter.FuncaoCreditoConverter;
import br.unitins.dto.common.PageRequest;
import br.unitins.dto.credito.CreditoCreateDTO;
import br.unitins.dto.credito.CreditoResponseDTO;
import br.unitins.dto.quadrinho.QuadrinhoResumoDTO;
import br.unitins.dto.quadrinista.QuadrinistaResponseDTO;
import br.unitins.exceptions.ConflictException;
import br.unitins.exceptions.ValidationException;
import br.unitins.mapper.CreditoMapper;
import br.unitins.model.BaseEntity;
import br.unitins.model.Credito;
import br.unitins.model.Quadrinho;
import br.unitins.model.Quadrinista;
import br.unitins.model.enums.FuncaoCredito;
import br.unitins.model.enums.GeneroQuadrinho;
import br.unitins.repository.CreditoRepository;
import br.unitins.repository.QuadrinhoRepository;
import br.unitins.repository.QuadrinistaRepository;
import br.unitins.repository.common.PageResult;
import jakarta.ws.rs.NotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CreditoServiceTest {

    @InjectMocks
    CreditoServiceImpl service;

    @Mock
    CreditoRepository repository;

    @Mock
    QuadrinhoRepository quadrinhoRepository;

    @Mock
    QuadrinistaRepository quadrinistaRepository;

    @Mock
    CreditoMapper mapper;

    @Test
    void funcaoCreditoConverter_deveConverterIdEEnumCorretamente() {
        FuncaoCreditoConverter converter = new FuncaoCreditoConverter();
        assertEquals(1L, converter.convertToDatabaseColumn(FuncaoCredito.ROTEIRISTA));
        assertEquals(FuncaoCredito.COLORISTA, converter.convertToEntityAttribute(4L));
        assertNull(converter.convertToDatabaseColumn(null));
        assertNull(converter.convertToEntityAttribute(null));
        assertThrows(ValidationException.class, () -> converter.convertToEntityAttribute(999L));
    }

    @Test
    void create_deveAssociarQuadrinhoEQuadrinistaEPersistir() {
        Quadrinho quadrinho = novoQuadrinho(1L);
        Quadrinista quadrinista = novoQuadrinista(2L);

        CreditoCreateDTO dto = new CreditoCreateDTO(FuncaoCredito.ROTEIRISTA, 1L, 2L);
        CreditoResponseDTO resposta = new CreditoResponseDTO(
                10L,
                FuncaoCredito.ROTEIRISTA,
                new QuadrinhoResumoDTO(1L, "Watchmen"),
                new QuadrinistaResponseDTO(2L, "Alan Moore", "Britânico", LocalDate.of(1953, 11, 18))
        );

        when(quadrinhoRepository.findById(1L)).thenReturn(quadrinho);
        when(quadrinistaRepository.findById(2L)).thenReturn(quadrinista);
        when(repository.existsDuplicado(1L, 2L, FuncaoCredito.ROTEIRISTA)).thenReturn(false);
        when(mapper.toResponseDTO(any(Credito.class))).thenReturn(resposta);

        CreditoResponseDTO resultado = service.create(dto);

        assertSame(resposta, resultado);
        ArgumentCaptor<Credito> captor = ArgumentCaptor.forClass(Credito.class);
        verify(repository).persist(captor.capture());
        assertEquals(FuncaoCredito.ROTEIRISTA, captor.getValue().getFuncao());
        assertSame(quadrinho, captor.getValue().getQuadrinho());
        assertSame(quadrinista, captor.getValue().getQuadrinista());
    }

    @Test
    void create_deveLancarConflictQuandoCreditoDuplicado() {
        when(quadrinhoRepository.findById(1L)).thenReturn(novoQuadrinho(1L));
        when(quadrinistaRepository.findById(2L)).thenReturn(novoQuadrinista(2L));
        when(repository.existsDuplicado(1L, 2L, FuncaoCredito.DESENHISTA)).thenReturn(true);

        assertThrows(ConflictException.class,
                () -> service.create(new CreditoCreateDTO(FuncaoCredito.DESENHISTA, 1L, 2L)));
    }

    @Test
    void createFindByIdUpdateEDelete_devemLancarNotFoundQuandoNaoExistirem() {
        CreditoCreateDTO dto = new CreditoCreateDTO(FuncaoCredito.CAPISTA, 99L, 99L);

        when(quadrinhoRepository.findById(99L)).thenReturn(null);
        assertThrows(NotFoundException.class, () -> service.create(dto));

        when(repository.findByIdComAssociacoes(999L)).thenReturn(null);
        when(repository.findById(999L)).thenReturn(null);
        when(repository.deleteById(999L)).thenReturn(false);
        assertThrows(NotFoundException.class, () -> service.findById(999L));
        assertThrows(NotFoundException.class, () -> service.update(999L, dto));
        assertThrows(NotFoundException.class, () -> service.delete(999L));
    }

    @Test
    void updateEConsultas_devemFuncionarCorretamente() {
        Quadrinho q1 = novoQuadrinho(1L);
        Quadrinista a1 = novoQuadrinista(2L);
        Credito credito = new Credito(FuncaoCredito.ROTEIRISTA, q1, a1);

        when(repository.findById(5L)).thenReturn(credito);
        when(quadrinhoRepository.findById(1L)).thenReturn(q1);
        when(quadrinistaRepository.findById(2L)).thenReturn(a1);
        when(repository.existsDuplicado(1L, 2L, FuncaoCredito.COLORISTA)).thenReturn(false);

        service.update(5L, new CreditoCreateDTO(FuncaoCredito.COLORISTA, 1L, 2L));
        assertEquals(FuncaoCredito.COLORISTA, credito.getFuncao());

        when(repository.buscarPaginado(isNull(), eq(1L), isNull(), any(PageRequest.class)))
                .thenReturn(new PageResult<>(List.of(credito), 1L));
        when(repository.buscarPaginado(isNull(), isNull(), eq(2L), any(PageRequest.class)))
                .thenReturn(new PageResult<>(List.of(credito), 1L));
        when(repository.buscarPaginado(eq(FuncaoCredito.COLORISTA), isNull(), isNull(), any(PageRequest.class)))
                .thenReturn(new PageResult<>(List.of(credito), 1L));
        when(mapper.toResponseDTO(List.of(credito))).thenReturn(List.of());

        assertEquals(List.of(), service.findAll(null, 1L, null, 0, 20, null, "asc").items());
        assertEquals(List.of(), service.findAll(null, null, 2L, 0, 20, null, "asc").items());
        assertEquals(List.of(), service.findAll(FuncaoCredito.COLORISTA, null, null, 0, 20, null, "asc").items());
    }

    private static Quadrinho novoQuadrinho(Long id) {
        Quadrinho q = new Quadrinho("Watchmen", "Clássico", GeneroQuadrinho.ACAO);
        setId(q, id);
        return q;
    }

    private static Quadrinista novoQuadrinista(Long id) {
        Quadrinista a = new Quadrinista("Alan Moore", "Britânico", LocalDate.of(1953, 11, 18));
        setId(a, id);
        return a;
    }

    private static void setId(BaseEntity entity, Long id) {
        try {
            Field idField = BaseEntity.class.getDeclaredField("id");
            idField.setAccessible(true);
            idField.set(entity, id);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }
}
