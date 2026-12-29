package br.unitins.repository;

import br.unitins.dto.common.PageRequest;
import br.unitins.model.Endereco;
import br.unitins.repository.common.PageResult;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.TypedQuery;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@ApplicationScoped
public class EnderecoRepository implements PanacheRepository<Endereco> {

    public Endereco findByIdComUsuario(Long id) {
        return getEntityManager().createQuery(
                        "SELECT e FROM Endereco e JOIN FETCH e.usuario WHERE e.id = :id",
                        Endereco.class
                )
                .setParameter("id", id)
                .getResultStream()
                .findFirst()
                .orElse(null);
    }

    public List<Endereco> findByUsuarioId(Long usuarioId) {
        return list("usuario.id", usuarioId);
    }

    public PageResult<Endereco> buscarPaginado(
            Long usuarioId,
            String cidade,
            String estado,
            PageRequest pageRequest
    ) {
        StringBuilder where = new StringBuilder(" WHERE 1=1");
        Map<String, Object> params = new LinkedHashMap<>();

        if (usuarioId != null) {
            where.append(" AND e.usuario.id = :usuarioId");
            params.put("usuarioId", usuarioId);
        }
        if (cidade != null && !cidade.isBlank()) {
            where.append(" AND UPPER(e.cidade) LIKE UPPER(:cidade)");
            params.put("cidade", "%" + cidade.trim() + "%");
        }
        if (estado != null && !estado.isBlank()) {
            where.append(" AND UPPER(e.estado) = UPPER(:estado)");
            params.put("estado", estado.trim());
        }

        TypedQuery<Long> countQuery = getEntityManager().createQuery(
                "SELECT COUNT(e) FROM Endereco e" + where, Long.class
        );
        params.forEach(countQuery::setParameter);
        long total = countQuery.getSingleResult();
        if (total == 0) {
            return new PageResult<>(List.of(), 0L);
        }

        TypedQuery<Endereco> dataQuery = getEntityManager().createQuery(
                "SELECT e FROM Endereco e" + where + pageRequest.orderByClause(), Endereco.class
        );
        params.forEach(dataQuery::setParameter);
        dataQuery.setFirstResult(pageRequest.offset());
        dataQuery.setMaxResults(pageRequest.size());

        return new PageResult<>(dataQuery.getResultList(), total);
    }
}
