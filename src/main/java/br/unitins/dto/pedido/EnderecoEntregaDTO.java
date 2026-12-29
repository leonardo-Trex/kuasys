package br.unitins.dto.pedido;

public record EnderecoEntregaDTO(
        String logradouro,
        String numero,
        String complemento,
        String bairro,
        String cidade,
        String estado,
        String cep
) {
}
