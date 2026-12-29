package br.unitins.repository;

import br.unitins.dto.common.PageRequest;
import br.unitins.model.Colecao;
import br.unitins.repository.common.PageResult;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.TypedQuery;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@ApplicationScoped
public class ColecaoRepository implements PanacheRepository<Colecao> {

    public Colecao findByIdComAssociacoes(Long id) {
        return getEntityManager().createQuery(
                        "SELECT DISTINCT c FROM Colecao c " +
                                "JOIN FETCH c.editora " +
                                "LEFT JOIN FETCH c.edicoes " +
                                "WHERE c.id = :id",
                        Colecao.class
                )
                .setParameter("id", id)
                .getResultStream()
                .findFirst()
                .orElse(null);
    }

    public PageResult<Colecao> buscarPaginado(
            String nome,
            Long editoraId,
            Boolean completa,
            PageRequest pageRequest
    ) {
        StringBuilder where = new StringBuilder(" WHERE 1=1");
        Map<String, Object> params = new LinkedHashMap<>();

        if (nome != null && !nome.isBlank()) {
            where.append(" AND UPPER(c.nome) LIKE UPPER(:nome)");
            params.put("nome", "%" + nome.trim() + "%");
        }
        if (editoraId != null) {
            where.append(" AND c.editora.id = :editoraId");
            params.put("editoraId", editoraId);
        }
        if (Boolean.TRUE.equals(completa)) {
            where.append(" AND c.dataFimPublicacao IS NOT NULL");
        } else if (Boolean.FALSE.equals(completa)) {
            where.append(" AND c.dataFimPublicacao IS NULL");
        }

        TypedQuery<Long> countQuery = getEntityManager().createQuery(
                "SELECT COUNT(c) FROM Colecao c" + where, Long.class
        );
        params.forEach(countQuery::setParameter);
        long total = countQuery.getSingleResult();
        if (total == 0) {
            return new PageResult<>(List.of(), 0L);
        }

        // Etapa 1: paginar apenas os IDs no banco (evita HHH90003004 em @OneToMany)
        TypedQuery<Long> idsQuery = getEntityManager().createQuery(
                "SELECT c.id FROM Colecao c" + where + pageRequest.orderByClause(), Long.class
        );
        params.forEach(idsQuery::setParameter);
        idsQuery.setFirstResult(pageRequest.offset());
        idsQuery.setMaxResults(pageRequest.size());
        List<Long> ids = idsQuery.getResultList();
        if (ids.isEmpty()) {
            return new PageResult<>(List.of(), total);
        }

        // Etapa 2: carregar associações em lote com JOIN FETCH e restaurar ordenação
        List<Colecao> carregadas = getEntityManager().createQuery(
                        "SELECT DISTINCT c FROM Colecao c " +
                                "JOIN FETCH c.editora " +
                                "LEFT JOIN FETCH c.edicoes " +
                                "WHERE c.id IN :ids",
                        Colecao.class
                )
                .setParameter("ids", ids)
                .getResultList();

        return new PageResult<>(reordenarPorIds(carregadas, ids), total);
    }

    static List<Colecao> reordenarPorIds(List<Colecao> entidades, List<Long> idsOrdenados) {
        Map<Long, Colecao> porId = new LinkedHashMap<>();
        for (Colecao c : entidades) {
            porId.put(c.getId(), c);
        }
        List<Colecao> resultado = new ArrayList<>(idsOrdenados.size());
        for (Long id : idsOrdenados) {
            Colecao c = porId.get(id);
            if (c != null) {
                resultado.add(c);
            }
        }
        return resultado;
    }
}
