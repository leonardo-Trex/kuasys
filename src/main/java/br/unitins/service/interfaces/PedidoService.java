package br.unitins.service.interfaces;

import br.unitins.dto.pedido.PedidoCreateDTO;
import br.unitins.dto.pedido.PedidoResponseDTO;
import br.unitins.model.enums.StatusPedido;

import java.time.LocalDateTime;
import java.util.List;

public interface PedidoService {

    PedidoResponseDTO createPedido(PedidoCreateDTO dto);

    List<PedidoResponseDTO> findAll();

    PedidoResponseDTO findById(Long id);

    List<PedidoResponseDTO> findByUsuario();

    PedidoResponseDTO atualizarStatus(Long id, StatusPedido novoStatus);

    PedidoResponseDTO cancelarPedido(Long id);

    int cancelarPedidosExpirados(LocalDateTime limite);
}
