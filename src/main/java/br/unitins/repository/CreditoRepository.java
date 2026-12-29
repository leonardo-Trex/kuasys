package br.unitins.repository;

import br.unitins.model.Credito;
import br.unitins.model.enums.FuncaoCredito;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;

@ApplicationScoped
public class CreditoRepository implements PanacheRepository<Credito> {

    public List<Credito> findByFuncao(FuncaoCredito funcao) {
        return list("funcao", funcao);
    }

    public List<Credito> findByQuadrinhoId(Long quadrinhoId) {
        return list("quadrinho.id", quadrinhoId);
    }

    public List<Credito> findByQuadrinistaId(Long quadrinistaId) {
        return list("quadrinista.id", quadrinistaId);
    }

    public boolean existsDuplicado(Long quadrinhoId, Long quadrinistaId, FuncaoCredito funcao) {
        return count("quadrinho.id = ?1 and quadrinista.id = ?2 and funcao = ?3",
                quadrinhoId, quadrinistaId, funcao) > 0;
    }
}
