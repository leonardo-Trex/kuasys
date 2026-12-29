package br.unitins.mapper;

import br.unitins.dto.itempedido.ItemPedidoResponseDTO;
import br.unitins.dto.pedido.PedidoResponseDTO;
import br.unitins.model.ItemPedido;
import br.unitins.model.Pedido;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA_CDI, uses = EnumMapper.class)
public interface PedidoMapper {

    @Mapping(target = "produtoId", source = "produto.id")
    @Mapping(target = "produtoNome", source = "produto.nome")
    @Mapping(target = "subTotal", expression = "java(item.calcularSubTotal())")
    ItemPedidoResponseDTO toItemResponseDTO(ItemPedido item);

    @Mapping(target = "usuarioId", source = "usuario.id")
    PedidoResponseDTO toResponseDTO(Pedido pedido);

    List<PedidoResponseDTO> toResponseDTOList(List<Pedido> pedidos);
}
