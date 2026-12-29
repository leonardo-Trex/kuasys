package br.unitins.service;

import br.unitins.dto.carrinho.CarrinhoCheckoutDTO;
import br.unitins.dto.carrinho.CarrinhoItemRequestDTO;
import br.unitins.dto.carrinho.CarrinhoItemResponseDTO;
import br.unitins.dto.carrinho.CarrinhoItemUpdateDTO;
import br.unitins.dto.carrinho.CarrinhoResponseDTO;
import br.unitins.dto.itempedido.ItemPedidoCreateDTO;
import br.unitins.dto.pedido.PedidoCreateDTO;
import br.unitins.dto.pedido.PedidoResponseDTO;
import br.unitins.exceptions.ConflictException;
import br.unitins.exceptions.ValidationException;
import br.unitins.model.Edicao;
import br.unitins.repository.CarrinhoRepository;
import br.unitins.repository.EdicaoRepository;
import br.unitins.security.CurrentUserService;
import br.unitins.service.interfaces.CarrinhoService;
import br.unitins.service.interfaces.PedidoService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.NotFoundException;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@ApplicationScoped
public class CarrinhoServiceImpl implements CarrinhoService {

    @Inject
    CarrinhoRepository carrinhoRepository;

    @Inject
    EdicaoRepository edicaoRepository;

    @Inject
    CurrentUserService currentUserService;

    @Inject
    PedidoService pedidoService;

    @Override
    public CarrinhoResponseDTO buscarCarrinho() {
        String keycloakId = currentUserService.getKeycloakId();
        Map<Long, Integer> itensRedis = carrinhoRepository.findItens(keycloakId);

        List<CarrinhoItemResponseDTO> itens = new ArrayList<>();
        int totalItens = 0;
        BigDecimal valorTotal = BigDecimal.ZERO;

        for (Map.Entry<Long, Integer> entry : itensRedis.entrySet()) {
            Long edicaoId = entry.getKey();
            int quantidade = entry.getValue();

            Edicao edicao = edicaoRepository.findById(edicaoId);
            if (edicao == null) {
                carrinhoRepository.removeItem(keycloakId, edicaoId);
                continue;
            }

            BigDecimal precoUnitario = edicao.getPreco() != null ? edicao.getPreco() : BigDecimal.ZERO;
            BigDecimal subTotal = precoUnitario.multiply(BigDecimal.valueOf(quantidade));
            int estoqueDisponivel = edicao.getEstoque() != null ? edicao.getEstoque() : 0;

            itens.add(new CarrinhoItemResponseDTO(
                    edicaoId,
                    edicao.getNome(),
                    precoUnitario,
                    quantidade,
                    estoqueDisponivel,
                    subTotal
            ));

            totalItens += quantidade;
            valorTotal = valorTotal.add(subTotal);
        }

        return new CarrinhoResponseDTO(itens, totalItens, valorTotal);
    }

    @Override
    public CarrinhoResponseDTO adicionarItem(CarrinhoItemRequestDTO dto) {
        String keycloakId = currentUserService.getKeycloakId();

        Edicao edicao = edicaoRepository.findById(dto.edicaoId());
        if (edicao == null) {
            throw new NotFoundException("Edição não encontrada.");
        }

        int quantidadeAtual = carrinhoRepository.getQuantidade(keycloakId, dto.edicaoId());
        int novaQuantidade = quantidadeAtual + dto.quantidade();
        validarEstoqueDisponivel(edicao, novaQuantidade);

        carrinhoRepository.putItem(keycloakId, dto.edicaoId(), novaQuantidade);
        return buscarCarrinho();
    }

    @Override
    public CarrinhoResponseDTO atualizarQuantidade(Long edicaoId, CarrinhoItemUpdateDTO dto) {
        String keycloakId = currentUserService.getKeycloakId();

        if (carrinhoRepository.getQuantidade(keycloakId, edicaoId) <= 0) {
            throw new NotFoundException("Item não encontrado no carrinho.");
        }

        Edicao edicao = edicaoRepository.findById(edicaoId);
        if (edicao == null) {
            carrinhoRepository.removeItem(keycloakId, edicaoId);
            throw new NotFoundException("Edição não encontrada.");
        }

        validarEstoqueDisponivel(edicao, dto.quantidade());

        carrinhoRepository.putItem(keycloakId, edicaoId, dto.quantidade());
        return buscarCarrinho();
    }

    @Override
    public void removerItem(Long edicaoId) {
        String keycloakId = currentUserService.getKeycloakId();
        carrinhoRepository.removeItem(keycloakId, edicaoId);
    }

    @Override
    public void limparCarrinho() {
        String keycloakId = currentUserService.getKeycloakId();
        carrinhoRepository.clear(keycloakId);
    }

    @Override
    public PedidoResponseDTO finalizarCheckout(CarrinhoCheckoutDTO dto) {
        String keycloakId = currentUserService.getKeycloakId();
        Map<Long, Integer> itensRedis = carrinhoRepository.findItens(keycloakId);

        if (itensRedis.isEmpty()) {
            throw new ValidationException("O carrinho está vazio.");
        }

        List<ItemPedidoCreateDTO> itensPedido = itensRedis.entrySet().stream()
                .map(entry -> new ItemPedidoCreateDTO(entry.getKey(), entry.getValue()))
                .toList();

        PedidoResponseDTO pedido = pedidoService.createPedido(new PedidoCreateDTO(dto.enderecoId(), itensPedido));

        // Limpa o carrinho no Redis somente após o commit bem-sucedido do Pedido no PostgreSQL
        carrinhoRepository.clear(keycloakId);

        return pedido;
    }

    private void validarEstoqueDisponivel(Edicao edicao, int quantidadeDesejada) {
        int disponivel = edicao.getEstoque() != null ? edicao.getEstoque() : 0;
        if (disponivel < quantidadeDesejada) {
            throw new ConflictException(
                    "Estoque insuficiente para a edição '" + edicao.getNome() + "'. Disponível: " + disponivel + "."
            );
        }
    }
}
