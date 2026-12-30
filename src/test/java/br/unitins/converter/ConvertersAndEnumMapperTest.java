package br.unitins.converter;

import br.unitins.exceptions.ValidationException;
import br.unitins.mapper.EnumMapper;
import br.unitins.model.enums.FuncaoCredito;
import br.unitins.model.enums.GeneroQuadrinho;
import br.unitins.model.enums.Perfil;
import br.unitins.model.enums.StatusPedido;
import br.unitins.model.enums.TipoCapa;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ConvertersAndEnumMapperTest {

    @Test
    void generoQuadrinhoConverter_deveConverterTodosOsValoresTratarNullERejeitarInvalido() {
        GeneroQuadrinhoConverter converter = new GeneroQuadrinhoConverter();
        for (GeneroQuadrinho valor : GeneroQuadrinho.values()) {
            Long id = converter.convertToDatabaseColumn(valor);
            assertEquals(valor.getId(), id);
            assertEquals(valor, converter.convertToEntityAttribute(id));
        }
        assertNull(converter.convertToDatabaseColumn(null));
        assertNull(converter.convertToEntityAttribute(null));
        assertThrows(ValidationException.class, () -> converter.convertToEntityAttribute(999L));
    }

    @Test
    void tipoCapaConverter_deveConverterTodosOsValoresTratarNullERejeitarInvalido() {
        TipoCapaConverter converter = new TipoCapaConverter();
        for (TipoCapa valor : TipoCapa.values()) {
            Long id = converter.convertToDatabaseColumn(valor);
            assertEquals(valor.getId(), id);
            assertEquals(valor, converter.convertToEntityAttribute(id));
        }
        assertNull(converter.convertToDatabaseColumn(null));
        assertNull(converter.convertToEntityAttribute(null));
        assertThrows(ValidationException.class, () -> converter.convertToEntityAttribute(999L));
    }

    @Test
    void statusPedidoConverter_deveConverterTodosOsValoresTratarNullERejeitarInvalido() {
        StatusPedidoConverter converter = new StatusPedidoConverter();
        for (StatusPedido valor : StatusPedido.values()) {
            Long id = converter.convertToDatabaseColumn(valor);
            assertEquals(valor.getId(), id);
            assertEquals(valor, converter.convertToEntityAttribute(id));
        }
        assertNull(converter.convertToDatabaseColumn(null));
        assertNull(converter.convertToEntityAttribute(null));
        assertThrows(ValidationException.class, () -> converter.convertToEntityAttribute(999L));
    }

    @Test
    void funcaoCreditoConverter_deveConverterTodosOsValoresTratarNullERejeitarInvalido() {
        FuncaoCreditoConverter converter = new FuncaoCreditoConverter();
        for (FuncaoCredito valor : FuncaoCredito.values()) {
            Long id = converter.convertToDatabaseColumn(valor);
            assertEquals(valor.getId(), id);
            assertEquals(valor, converter.convertToEntityAttribute(id));
        }
        assertNull(converter.convertToDatabaseColumn(null));
        assertNull(converter.convertToEntityAttribute(null));
        assertThrows(ValidationException.class, () -> converter.convertToEntityAttribute(999L));
    }

    @Test
    void enumMapper_deveMapearBidirecionalmenteTodosOsEnumsETratarNull() {
        EnumMapper mapper = new EnumMapper() {};

        assertEquals(StatusPedido.PAGO, mapper.mapStatusPedido(3L));
        assertEquals(3L, mapper.mapStatusPedido(StatusPedido.PAGO));
        assertNull(mapper.mapStatusPedido((Long) null));
        assertNull(mapper.mapStatusPedido((StatusPedido) null));

        assertEquals(Perfil.ADMIN, mapper.mapPerfil(1L));
        assertEquals(1L, mapper.mapPerfil(Perfil.ADMIN));
        assertNull(mapper.mapPerfil((Long) null));
        assertNull(mapper.mapPerfil((Perfil) null));

        assertEquals(GeneroQuadrinho.TERROR, mapper.mapGeneroQuadrinho(5L));
        assertEquals(5L, mapper.mapGeneroQuadrinho(GeneroQuadrinho.TERROR));
        assertNull(mapper.mapGeneroQuadrinho((Long) null));
        assertNull(mapper.mapGeneroQuadrinho((GeneroQuadrinho) null));

        assertEquals(TipoCapa.LUXO, mapper.mapTipoCapa(4L));
        assertEquals(4L, mapper.mapTipoCapa(TipoCapa.LUXO));
        assertNull(mapper.mapTipoCapa((Long) null));
        assertNull(mapper.mapTipoCapa((TipoCapa) null));

        assertThrows(ValidationException.class, () -> mapper.mapTipoCapa(999L));
    }
}
