package br.unitins.service.interfaces;

import br.unitins.dto.common.PageResponseDTO;
import br.unitins.dto.pedido.PedidoCreateDTO;
import br.unitins.dto.pedido.PedidoResponseDTO;
import br.unitins.model.enums.StatusPedido;

import java.time.LocalDateTime;

public interface PedidoService {

    PedidoResponseDTO createPedido(PedidoCreateDTO dto);

    PageResponseDTO<PedidoResponseDTO> findAll(
            StatusPedido status,
            Long usuarioId,
            int page,
            int size,
            String sort,
            String direction
    );

    PedidoResponseDTO findById(Long id);

    PageResponseDTO<PedidoResponseDTO> findByUsuario(
            StatusPedido status,
            int page,
            int size,
            String sort,
            String direction
    );

    PedidoResponseDTO atualizarStatus(Long id, StatusPedido novoStatus);

    PedidoResponseDTO cancelarPedido(Long id);

    int cancelarPedidosExpirados(LocalDateTime limite);
}
