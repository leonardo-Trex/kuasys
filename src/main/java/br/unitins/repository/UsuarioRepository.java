package br.unitins.repository;

import br.unitins.dto.common.PageRequest;
import br.unitins.model.Usuario;
import br.unitins.repository.common.PageResult;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.TypedQuery;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@ApplicationScoped
public class UsuarioRepository implements PanacheRepository<Usuario> {

    public PageResult<Usuario> buscarPaginado(String nome, Boolean ativo, PageRequest pageRequest) {
        StringBuilder where = new StringBuilder(" WHERE 1=1");
        Map<String, Object> params = new LinkedHashMap<>();

        if (nome != null && !nome.isBlank()) {
            where.append(" AND UPPER(u.nome) LIKE UPPER(:nome)");
            params.put("nome", "%" + nome.trim() + "%");
        }
        if (ativo != null) {
            where.append(" AND u.ativo = :ativo");
            params.put("ativo", ativo);
        }

        TypedQuery<Long> countQuery = getEntityManager().createQuery(
                "SELECT COUNT(u) FROM Usuario u" + where, Long.class
        );
        params.forEach(countQuery::setParameter);
        long total = countQuery.getSingleResult();
        if (total == 0) {
            return new PageResult<>(List.of(), 0L);
        }

        TypedQuery<Usuario> dataQuery = getEntityManager().createQuery(
                "SELECT u FROM Usuario u" + where + pageRequest.orderByClause(), Usuario.class
        );
        params.forEach(dataQuery::setParameter);
        dataQuery.setFirstResult(pageRequest.offset());
        dataQuery.setMaxResults(pageRequest.size());

        return new PageResult<>(dataQuery.getResultList(), total);
    }

    public Usuario findByEmail(String email) {
        return find("email", email).firstResult();
    }

    public Usuario findByCpf(String cpf) {
        return find("cpf", cpf).firstResult();
    }

    public Usuario findByKeycloakId(String keycloakId) {
        return find("keycloakId", keycloakId).firstResult();
    }

}
