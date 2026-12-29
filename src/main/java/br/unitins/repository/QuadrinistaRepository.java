package br.unitins.repository;

import br.unitins.dto.common.PageRequest;
import br.unitins.model.Quadrinista;
import br.unitins.repository.common.PageResult;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.TypedQuery;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@ApplicationScoped
public class QuadrinistaRepository implements PanacheRepository<Quadrinista> {

    public PageResult<Quadrinista> buscarPaginado(
            String nome,
            String nacionalidade,
            PageRequest pageRequest
    ) {
        StringBuilder where = new StringBuilder(" WHERE 1=1");
        Map<String, Object> params = new LinkedHashMap<>();

        if (nome != null && !nome.isBlank()) {
            where.append(" AND UPPER(q.nome) LIKE UPPER(:nome)");
            params.put("nome", "%" + nome.trim() + "%");
        }
        if (nacionalidade != null && !nacionalidade.isBlank()) {
            where.append(" AND UPPER(q.nacionalidade) LIKE UPPER(:nacionalidade)");
            params.put("nacionalidade", "%" + nacionalidade.trim() + "%");
        }

        TypedQuery<Long> countQuery = getEntityManager().createQuery(
                "SELECT COUNT(q) FROM Quadrinista q" + where, Long.class
        );
        params.forEach(countQuery::setParameter);
        long total = countQuery.getSingleResult();
        if (total == 0) {
            return new PageResult<>(List.of(), 0L);
        }

        TypedQuery<Quadrinista> dataQuery = getEntityManager().createQuery(
                "SELECT q FROM Quadrinista q" + where + pageRequest.orderByClause(), Quadrinista.class
        );
        params.forEach(dataQuery::setParameter);
        dataQuery.setFirstResult(pageRequest.offset());
        dataQuery.setMaxResults(pageRequest.size());

        return new PageResult<>(dataQuery.getResultList(), total);
    }
}
