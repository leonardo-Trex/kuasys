package br.unitins.service;

import br.unitins.dto.itempedido.ItemPedidoCreateDTO;
import br.unitins.dto.pedido.PedidoCreateDTO;
import br.unitins.dto.pedido.PedidoResponseDTO;
import br.unitins.exceptions.ValidationException;
import br.unitins.mapper.PedidoMapper;
import br.unitins.model.Edicao;
import br.unitins.model.Endereco;
import br.unitins.model.EnderecoEntrega;
import br.unitins.model.ItemPedido;
import br.unitins.model.Pedido;
import br.unitins.model.Usuario;
import br.unitins.model.enums.StatusPedido;
import br.unitins.repository.EdicaoRepository;
import br.unitins.repository.EnderecoRepository;
import br.unitins.repository.PedidoRepository;
import br.unitins.security.CurrentUserService;
import br.unitins.service.interfaces.PedidoService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;

import java.time.LocalDateTime;
import java.util.List;

@ApplicationScoped
public class PedidoServiceImpl implements PedidoService {

    @Inject
    CurrentUserService currentUserService;

    @Inject
    EdicaoRepository edicaoRepository;

    @Inject
    EnderecoRepository enderecoRepository;

    @Inject
    PedidoMapper mapper;

    @Inject
    PedidoRepository pedidoRepository;

    @Override
    @Transactional
    public PedidoResponseDTO createPedido(PedidoCreateDTO dto) {
        if (dto == null || dto.itens() == null || dto.itens().isEmpty()) {
            throw new ValidationException("O pedido deve conter ao menos um item.");
        }

        Usuario usuario = currentUserService.getUsuarioAutenticado();

        Endereco endereco = dto.enderecoId() != null ? enderecoRepository.findById(dto.enderecoId()) : null;
        if (endereco == null) {
            throw new NotFoundException("Endereço de entrega não encontrado.");
        }
        currentUserService.assertOwnerOrAdmin(endereco.getUsuario());

        Pedido pedido = new Pedido(usuario, EnderecoEntrega.from(endereco));

        for (ItemPedidoCreateDTO item : dto.itens()) {
            pedido.addItem(createItemPedido(item));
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

    @Override
    @Transactional
    public PedidoResponseDTO atualizarStatus(Long id, StatusPedido novoStatus) {
        Pedido pedido = pedidoRepository.findById(id);
        if (pedido == null) {
            throw new NotFoundException("Pedido não encontrado.");
        }
        if (novoStatus == StatusPedido.CANCELADO) {
            pedido.cancelar(true);
        } else {
            pedido.avancarStatus(novoStatus);
        }
        return mapper.toResponseDTO(pedido);
    }

    @Override
    @Transactional
    public PedidoResponseDTO cancelarPedido(Long id) {
        Pedido pedido = pedidoRepository.findById(id);
        if (pedido == null) {
            throw new NotFoundException("Pedido não encontrado.");
        }
        currentUserService.assertOwnerOrAdmin(pedido.getUsuario());
        pedido.cancelar(currentUserService.isAdmin());
        return mapper.toResponseDTO(pedido);
    }

    @Override
    @Transactional
    public int cancelarPedidosExpirados(LocalDateTime limite) {
        List<Pedido> expirados = pedidoRepository.findExpiradosAntesDe(limite);
        for (Pedido pedido : expirados) {
            pedido.cancelar(true);
        }
        return expirados.size();
    }

    private ItemPedido createItemPedido(ItemPedidoCreateDTO dto) {
        if (dto == null || dto.quantidade() == null || dto.quantidade() <= 0) {
            throw new ValidationException("A quantidade do item deve ser maior que zero.");
        }

        Edicao edicao = edicaoRepository.findById(dto.edicaoId());
        if (edicao == null) {
            throw new NotFoundException("Edição não encontrada: " + dto.edicaoId());
        }
        if (edicao.getPreco() == null || edicao.getPreco().signum() <= 0) {
            throw new ValidationException("A edição '" + edicao.getNome() + "' não possui preço válido.");
        }

        edicao.baixarEstoque(dto.quantidade());

        ItemPedido ip = new ItemPedido();
        ip.setProduto(edicao);
        ip.setQuantidade(dto.quantidade());
        ip.setPrecoUnitario(edicao.getPreco());
        return ip;
    }

}
