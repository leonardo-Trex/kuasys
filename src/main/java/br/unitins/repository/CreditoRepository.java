package br.unitins.repository;

import br.unitins.dto.common.PageRequest;
import br.unitins.model.Credito;
import br.unitins.model.enums.FuncaoCredito;
import br.unitins.repository.common.PageResult;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.TypedQuery;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@ApplicationScoped
public class CreditoRepository implements PanacheRepository<Credito> {

    public Credito findByIdComAssociacoes(Long id) {
        return getEntityManager().createQuery(
                        "SELECT c FROM Credito c " +
                                "JOIN FETCH c.quadrinho " +
                                "JOIN FETCH c.quadrinista " +
                                "WHERE c.id = :id",
                        Credito.class
                )
                .setParameter("id", id)
                .getResultStream()
                .findFirst()
                .orElse(null);
    }

    public PageResult<Credito> buscarPaginado(
            FuncaoCredito funcao,
            Long quadrinhoId,
            Long quadrinistaId,
            PageRequest pageRequest
    ) {
        StringBuilder where = new StringBuilder(" WHERE 1=1");
        Map<String, Object> params = new LinkedHashMap<>();

        if (funcao != null) {
            where.append(" AND c.funcao = :funcao");
            params.put("funcao", funcao);
        }
        if (quadrinhoId != null) {
            where.append(" AND c.quadrinho.id = :quadrinhoId");
            params.put("quadrinhoId", quadrinhoId);
        }
        if (quadrinistaId != null) {
            where.append(" AND c.quadrinista.id = :quadrinistaId");
            params.put("quadrinistaId", quadrinistaId);
        }

        TypedQuery<Long> countQuery = getEntityManager().createQuery(
                "SELECT COUNT(c) FROM Credito c" + where, Long.class
        );
        params.forEach(countQuery::setParameter);
        long total = countQuery.getSingleResult();
        if (total == 0) {
            return new PageResult<>(List.of(), 0L);
        }

        TypedQuery<Credito> dataQuery = getEntityManager().createQuery(
                "SELECT c FROM Credito c " +
                        "JOIN FETCH c.quadrinho " +
                        "JOIN FETCH c.quadrinista" +
                        where +
                        pageRequest.orderByClause(),
                Credito.class
        );
        params.forEach(dataQuery::setParameter);
        dataQuery.setFirstResult(pageRequest.offset());
        dataQuery.setMaxResults(pageRequest.size());

        return new PageResult<>(dataQuery.getResultList(), total);
    }

    public boolean existsDuplicado(Long quadrinhoId, Long quadrinistaId, FuncaoCredito funcao) {
        return count("quadrinho.id = ?1 and quadrinista.id = ?2 and funcao = ?3",
                quadrinhoId, quadrinistaId, funcao) > 0;
    }
}
