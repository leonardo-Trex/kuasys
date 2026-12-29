package br.unitins.repository;

import br.unitins.dto.common.PageRequest;
import br.unitins.model.Quadrinho;
import br.unitins.model.enums.GeneroQuadrinho;
import br.unitins.repository.common.PageResult;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.TypedQuery;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@ApplicationScoped
public class QuadrinhoRepository implements PanacheRepository<Quadrinho> {

    public PageResult<Quadrinho> buscarPaginado(
            String titulo,
            GeneroQuadrinho genero,
            PageRequest pageRequest
    ) {
        StringBuilder where = new StringBuilder(" WHERE 1=1");
        Map<String, Object> params = new LinkedHashMap<>();

        if (titulo != null && !titulo.isBlank()) {
            where.append(" AND UPPER(q.titulo) LIKE UPPER(:titulo)");
            params.put("titulo", "%" + titulo.trim() + "%");
        }
        if (genero != null) {
            where.append(" AND q.genero = :genero");
            params.put("genero", genero);
        }

        TypedQuery<Long> countQuery = getEntityManager().createQuery(
                "SELECT COUNT(q) FROM Quadrinho q" + where, Long.class
        );
        params.forEach(countQuery::setParameter);
        long total = countQuery.getSingleResult();
        if (total == 0) {
            return new PageResult<>(List.of(), 0L);
        }

        TypedQuery<Quadrinho> dataQuery = getEntityManager().createQuery(
                "SELECT q FROM Quadrinho q" + where + pageRequest.orderByClause(), Quadrinho.class
        );
        params.forEach(dataQuery::setParameter);
        dataQuery.setFirstResult(pageRequest.offset());
        dataQuery.setMaxResults(pageRequest.size());

        return new PageResult<>(dataQuery.getResultList(), total);
    }
}
