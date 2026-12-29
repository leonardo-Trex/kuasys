package br.unitins.dto.pedido;

import br.unitins.dto.itempedido.ItemPedidoResponseDTO;
import br.unitins.model.enums.StatusPedido;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record PedidoResponseDTO(
        Long id,
        Long usuarioId,
        LocalDateTime dataPedido,
        StatusPedido statusPedido,
        BigDecimal valorTotal,
        EnderecoEntregaDTO enderecoEntrega,
        List<ItemPedidoResponseDTO> itens
) {

}
