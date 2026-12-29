package br.unitins.service.interfaces;

import br.unitins.dto.pedido.PedidoCreateDTO;
import br.unitins.dto.pedido.PedidoResponseDTO;

import java.util.List;

public interface PedidoService {

    PedidoResponseDTO createPedido(PedidoCreateDTO dto);

    List<PedidoResponseDTO> findAll();

    PedidoResponseDTO findById(Long id);

    List<PedidoResponseDTO> findByUsuario();

//    BigDecimal total();
}
