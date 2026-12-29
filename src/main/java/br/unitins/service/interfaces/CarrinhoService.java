package br.unitins.service.interfaces;

import br.unitins.dto.carrinho.CarrinhoCheckoutDTO;
import br.unitins.dto.carrinho.CarrinhoItemRequestDTO;
import br.unitins.dto.carrinho.CarrinhoItemUpdateDTO;
import br.unitins.dto.carrinho.CarrinhoResponseDTO;
import br.unitins.dto.pedido.PedidoResponseDTO;

public interface CarrinhoService {

    CarrinhoResponseDTO buscarCarrinho();

    CarrinhoResponseDTO adicionarItem(CarrinhoItemRequestDTO dto);

    CarrinhoResponseDTO atualizarQuantidade(Long edicaoId, CarrinhoItemUpdateDTO dto);

    void removerItem(Long edicaoId);

    void limparCarrinho();

    PedidoResponseDTO finalizarCheckout(CarrinhoCheckoutDTO dto);
}
