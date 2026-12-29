package br.unitins.repository;

import br.unitins.dto.common.PageRequest;
import br.unitins.model.Edicao;
import br.unitins.model.enums.TipoCapa;
import br.unitins.repository.common.PageResult;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.TypedQuery;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@ApplicationScoped
public class EdicaoRepository implements PanacheRepository<Edicao> {

    public Edicao findByIdComAssociacoes(Long id) {
        return getEntityManager().createQuery(
                        "SELECT e FROM Edicao e " +
                                "LEFT JOIN FETCH e.colecao " +
                                "JOIN FETCH e.editora " +
                                "JOIN FETCH e.quadrinho " +
                                "WHERE e.id = :id",
                        Edicao.class
                )
                .setParameter("id", id)
                .getResultStream()
                .findFirst()
                .orElse(null);
    }

    public PageResult<Edicao> buscarPaginado(
            String nome,
            Long editoraId,
            Long colecaoId,
            Long quadrinhoId,
            TipoCapa tipoCapa,
            Boolean disponivel,
            BigDecimal precoMin,
            BigDecimal precoMax,
            PageRequest pageRequest
    ) {
        StringBuilder where = new StringBuilder(" WHERE 1=1");
        Map<String, Object> params = new LinkedHashMap<>();

        if (nome != null && !nome.isBlank()) {
            where.append(" AND UPPER(e.nome) LIKE UPPER(:nome)");
            params.put("nome", "%" + nome.trim() + "%");
        }
        if (editoraId != null) {
            where.append(" AND e.editora.id = :editoraId");
            params.put("editoraId", editoraId);
        }
        if (colecaoId != null) {
            where.append(" AND e.colecao.id = :colecaoId");
            params.put("colecaoId", colecaoId);
        }
        if (quadrinhoId != null) {
            where.append(" AND e.quadrinho.id = :quadrinhoId");
            params.put("quadrinhoId", quadrinhoId);
        }
        if (tipoCapa != null) {
            where.append(" AND e.tipoCapa = :tipoCapa");
            params.put("tipoCapa", tipoCapa);
        }
        if (Boolean.TRUE.equals(disponivel)) {
            where.append(" AND e.estoque > 0");
        } else if (Boolean.FALSE.equals(disponivel)) {
            where.append(" AND e.estoque = 0");
        }
        if (precoMin != null) {
            where.append(" AND e.preco >= :precoMin");
            params.put("precoMin", precoMin);
        }
        if (precoMax != null) {
            where.append(" AND e.preco <= :precoMax");
            params.put("precoMax", precoMax);
        }

        TypedQuery<Long> countQuery = getEntityManager().createQuery(
                "SELECT COUNT(e) FROM Edicao e" + where, Long.class
        );
        params.forEach(countQuery::setParameter);
        long total = countQuery.getSingleResult();
        if (total == 0) {
            return new PageResult<>(List.of(), 0L);
        }

        TypedQuery<Edicao> dataQuery = getEntityManager().createQuery(
                "SELECT e FROM Edicao e " +
                        "LEFT JOIN FETCH e.colecao " +
                        "JOIN FETCH e.editora " +
                        "JOIN FETCH e.quadrinho" +
                        where +
                        pageRequest.orderByClause(),
                Edicao.class
        );
        params.forEach(dataQuery::setParameter);
        dataQuery.setFirstResult(pageRequest.offset());
        dataQuery.setMaxResults(pageRequest.size());

        return new PageResult<>(dataQuery.getResultList(), total);
    }
}
