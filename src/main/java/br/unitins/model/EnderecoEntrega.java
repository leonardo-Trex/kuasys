package br.unitins.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class EnderecoEntrega {

    @Column(name = "entrega_logradouro", length = 150)
    private String logradouro;

    @Column(name = "entrega_numero", length = 20)
    private String numero;

    @Column(name = "entrega_complemento", length = 100)
    private String complemento;

    @Column(name = "entrega_bairro", length = 80)
    private String bairro;

    @Column(name = "entrega_cidade", length = 80)
    private String cidade;

    @Column(name = "entrega_estado", length = 2)
    private String estado;

    @Column(name = "entrega_cep", length = 9)
    private String cep;

    protected EnderecoEntrega() {
    }

    private EnderecoEntrega(String logradouro, String numero, String complemento,
                            String bairro, String cidade, String estado, String cep) {
        this.logradouro = logradouro;
        this.numero = numero;
        this.complemento = complemento;
        this.bairro = bairro;
        this.cidade = cidade;
        this.estado = estado;
        this.cep = cep;
    }

    public static EnderecoEntrega from(Endereco endereco) {
        if (endereco == null) {
            return null;
        }
        return new EnderecoEntrega(
                endereco.getLogradouro(),
                endereco.getNumero(),
                endereco.getComplemento(),
                endereco.getBairro(),
                endereco.getCidade(),
                endereco.getEstado(),
                endereco.getCep()
        );
    }

    public String getLogradouro() {
        return logradouro;
    }

    public String getNumero() {
        return numero;
    }

    public String getComplemento() {
        return complemento;
    }

    public String getBairro() {
        return bairro;
    }

    public String getCidade() {
        return cidade;
    }

    public String getEstado() {
        return estado;
    }

    public String getCep() {
        return cep;
    }
}
