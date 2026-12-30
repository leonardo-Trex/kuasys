package br.unitins.service;

import br.unitins.dto.common.PageRequest;
import br.unitins.dto.common.PageResponseDTO;
import br.unitins.dto.itempedido.ItemPedidoCreateDTO;
import br.unitins.dto.pedido.PedidoCreateDTO;
import br.unitins.dto.pedido.PedidoResponseDTO;
import br.unitins.exceptions.ValidationException;
import br.unitins.mapper.PedidoMapper;
import br.unitins.model.Edicao;
import br.unitins.model.Endereco;
import br.unitins.model.EnderecoEntrega;
import br.unitins.model.Pedido;
import br.unitins.model.Usuario;
import br.unitins.model.enums.StatusPedido;
import br.unitins.repository.EdicaoRepository;
import br.unitins.repository.EnderecoRepository;
import br.unitins.repository.PedidoRepository;
import br.unitins.repository.common.PageResult;
import br.unitins.security.CurrentUserService;
import br.unitins.service.interfaces.PedidoService;
import io.micrometer.core.instrument.MeterRegistry;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@ApplicationScoped
public class PedidoServiceImpl implements PedidoService {

    private static final Map<String, String> SORT_FIELDS = Map.of(
            "id", "p.id",
            "dataPedido", "p.dataPedido",
            "valorTotal", "p.valorTotal",
            "statusPedido", "p.statusPedido"
    );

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

    @Inject
    MeterRegistry meterRegistry;

    @Override
    @Transactional
    public PedidoResponseDTO createPedido(PedidoCreateDTO dto) {
        if (dto == null || dto.itens() == null || dto.itens().isEmpty()) {
            throw new ValidationException("O pedido deve conter ao menos um item.");
        }

        Usuario usuario = currentUserService.getUsuarioAutenticado();

        Endereco endereco = dto.enderecoId() != null ? enderecoRepository.findByIdComUsuario(dto.enderecoId()) : null;
        if (endereco == null) {
            throw new NotFoundException("Endereço de entrega não encontrado.");
        }
        currentUserService.assertOwnerOrAdmin(endereco.getUsuario());

        Pedido pedido = new Pedido(usuario, EnderecoEntrega.from(endereco));

        for (ItemPedidoCreateDTO item : dto.itens()) {
            adicionarItemAoPedido(pedido, item);
        }

        pedidoRepository.persist(pedido);
        incrementCounter("kuasys.pedidos.criados", 1);

        return mapper.toResponseDTO(pedido);
    }

    @Override
    public PageResponseDTO<PedidoResponseDTO> findAll(
            StatusPedido status,
            Long usuarioId,
            int page,
            int size,
            String sort,
            String direction
    ) {
        PageRequest pageRequest = PageRequest.of(page, size, sort, direction, SORT_FIELDS, "dataPedido", "desc");
        PageResult<Pedido> resultado = pedidoRepository.buscarPaginado(status, usuarioId, pageRequest);
        return PageResponseDTO.of(
                mapper.toResponseDTOList(resultado.items()),
                pageRequest.page(),
                pageRequest.size(),
                resultado.totalElements()
        );
    }

    @Override
    public PedidoResponseDTO findById(Long id) {
        Pedido pedido = pedidoRepository.findByIdComItens(id);
        if (pedido == null) {
            throw new NotFoundException("Pedido não encontrado.");
        }
        currentUserService.assertOwnerOrAdmin(pedido.getUsuario());
        return mapper.toResponseDTO(pedido);
    }

    @Override
    public PageResponseDTO<PedidoResponseDTO> findByUsuario(
            StatusPedido status,
            int page,
            int size,
            String sort,
            String direction
    ) {
        Usuario usuario = currentUserService.getUsuarioAutenticado();
        PageRequest pageRequest = PageRequest.of(page, size, sort, direction, SORT_FIELDS, "dataPedido", "desc");
        PageResult<Pedido> resultado = pedidoRepository.buscarPaginado(status, usuario.getId(), pageRequest);
        return PageResponseDTO.of(
                mapper.toResponseDTOList(resultado.items()),
                pageRequest.page(),
                pageRequest.size(),
                resultado.totalElements()
        );
    }

    @Override
    @Transactional
    public PedidoResponseDTO atualizarStatus(Long id, StatusPedido novoStatus) {
        Pedido pedido = pedidoRepository.findByIdComItens(id);
        if (pedido == null) {
            throw new NotFoundException("Pedido não encontrado.");
        }
        if (novoStatus == StatusPedido.CANCELADO) {
            pedido.cancelar(true);
            incrementCounter("kuasys.pedidos.cancelados", 1);
        } else {
            pedido.avancarStatus(novoStatus);
        }
        return mapper.toResponseDTO(pedido);
    }

    @Override
    @Transactional
    public PedidoResponseDTO cancelarPedido(Long id) {
        Pedido pedido = pedidoRepository.findByIdComItens(id);
        if (pedido == null) {
            throw new NotFoundException("Pedido não encontrado.");
        }
        currentUserService.assertOwnerOrAdmin(pedido.getUsuario());
        pedido.cancelar(currentUserService.isAdmin());
        incrementCounter("kuasys.pedidos.cancelados", 1);
        return mapper.toResponseDTO(pedido);
    }

    @Override
    @Transactional
    public int cancelarPedidosExpirados(LocalDateTime limite) {
        List<Pedido> expirados = pedidoRepository.findExpiradosAntesDe(limite);
        for (Pedido pedido : expirados) {
            pedido.cancelar(true);
        }
        if (!expirados.isEmpty()) {
            incrementCounter("kuasys.pedidos.expirados", expirados.size());
        }
        return expirados.size();
    }

    private void incrementCounter(String metricName, double amount) {
        if (meterRegistry != null && amount > 0) {
            meterRegistry.counter(metricName).increment(amount);
        }
    }

    private void adicionarItemAoPedido(Pedido pedido, ItemPedidoCreateDTO dto) {
        if (dto == null || dto.quantidade() == null || dto.quantidade() <= 0) {
            throw new ValidationException("A quantidade do item deve ser maior que zero.");
        }

        Edicao edicao = edicaoRepository.findById(dto.edicaoId());
        if (edicao == null) {
            throw new NotFoundException("Edição não encontrada: " + dto.edicaoId());
        }

        pedido.adicionarItem(edicao, dto.quantidade());
        edicao.baixarEstoque(dto.quantidade());
    }

}
