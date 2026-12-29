package br.unitins.repository;

import br.unitins.dto.common.PageRequest;
import br.unitins.model.Editora;
import br.unitins.repository.common.PageResult;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.TypedQuery;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@ApplicationScoped
public class EditoraRepository implements PanacheRepository<Editora> {

    public PageResult<Editora> buscarPaginado(String nome, PageRequest pageRequest) {
        StringBuilder where = new StringBuilder(" WHERE 1=1");
        Map<String, Object> params = new LinkedHashMap<>();

        if (nome != null && !nome.isBlank()) {
            where.append(" AND UPPER(e.nome) LIKE UPPER(:nome)");
            params.put("nome", "%" + nome.trim() + "%");
        }

        TypedQuery<Long> countQuery = getEntityManager().createQuery(
                "SELECT COUNT(e) FROM Editora e" + where, Long.class
        );
        params.forEach(countQuery::setParameter);
        long total = countQuery.getSingleResult();
        if (total == 0) {
            return new PageResult<>(List.of(), 0L);
        }

        TypedQuery<Editora> dataQuery = getEntityManager().createQuery(
                "SELECT e FROM Editora e" + where + pageRequest.orderByClause(), Editora.class
        );
        params.forEach(dataQuery::setParameter);
        dataQuery.setFirstResult(pageRequest.offset());
        dataQuery.setMaxResults(pageRequest.size());

        return new PageResult<>(dataQuery.getResultList(), total);
    }
}
