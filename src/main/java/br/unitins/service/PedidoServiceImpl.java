/*
 * Essa classe é tenso
 *
 *
 *
 *
 *
 *
 * */

package br.unitins.service;

import br.unitins.dto.itempedido.ItemPedidoCreateDTO;
import br.unitins.dto.pedido.PedidoCreateDTO;
import br.unitins.dto.pedido.PedidoResponseDTO;
import br.unitins.exceptions.ValidationException;
import br.unitins.mapper.PedidoMapper;
import br.unitins.model.Edicao;
import br.unitins.model.ItemPedido;
import br.unitins.model.Pedido;
import br.unitins.model.Usuario;
import br.unitins.repository.EdicaoRepository;
import br.unitins.repository.PedidoRepository;
import br.unitins.security.CurrentUserService;
import br.unitins.service.interfaces.PedidoService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;

import java.util.List;

@ApplicationScoped
public class PedidoServiceImpl implements PedidoService {

    @Inject
    CurrentUserService currentUserService;

    @Inject
    EdicaoRepository edicaoRepository;

    @Inject
    PedidoMapper mapper;

    @Inject
    PedidoRepository pedidoRepository;

    @Override
    public PedidoResponseDTO finalizarCompra(String usuarioId) {
        return null;
    }

    @Override
    @Transactional
    public PedidoResponseDTO createPedido(PedidoCreateDTO dto) {
        if (dto == null || dto.itens() == null || dto.itens().isEmpty()) {
            throw new ValidationException("O pedido deve conter ao menos um item.");
        }

        Usuario usuario = currentUserService.getUsuarioAutenticado();

        Pedido pedido = new Pedido(usuario);

        for (ItemPedidoCreateDTO item : dto.itens()) {
            pedido.addItem(createItemPedido(item)); // addItem define internamente o Pedido de ItemPedido
        }

        pedido.calcularTotal();

        pedidoRepository.persist(pedido);

        return mapper.toResponseDTO(pedido);
    }

    @Override
    public List<PedidoResponseDTO> findAll() {
        List<Pedido> pedidos = pedidoRepository.findAll().list();
        return mapper.toResponseDTOList(pedidos);
    }

    @Override
    public PedidoResponseDTO findById(Long id) {
        Pedido pedido = pedidoRepository.findById(id);
        if (pedido == null) {
            throw new NotFoundException("Pedido não encontrado.");
        }
        currentUserService.assertOwnerOrAdmin(pedido.getUsuario());
        return mapper.toResponseDTO(pedido);
    }

    @Override
    public List<PedidoResponseDTO> findByUsuario() {
        Usuario usuario = currentUserService.getUsuarioAutenticado();
        List<Pedido> pedidos = pedidoRepository.findByUsuarioId(usuario.getId());
        return mapper.toResponseDTOList(pedidos);
    }

    private ItemPedido createItemPedido(ItemPedidoCreateDTO dto) {
        ItemPedido ip = new ItemPedido();

        Edicao e = edicaoRepository.findById(dto.edicaoId());
        if (e == null) {
            throw new NotFoundException("Edição não encontrada: " + dto.edicaoId());
        }
        ip.setProduto(e);
        ip.setQuantidade(dto.quantidade());
        ip.setPrecoUnitario(e.getPreco());
        return ip;
    }

}
