package br.unitins.repository;

import br.unitins.dto.common.PageRequest;
import br.unitins.model.Pedido;
import br.unitins.model.enums.StatusPedido;
import br.unitins.repository.common.PageResult;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.TypedQuery;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@ApplicationScoped
public class PedidoRepository implements PanacheRepository<Pedido> {

    public Pedido findByIdComItens(Long id) {
        return getEntityManager().createQuery(
                        "SELECT DISTINCT p FROM Pedido p " +
                                "JOIN FETCH p.usuario " +
                                "LEFT JOIN FETCH p.itens i " +
                                "LEFT JOIN FETCH i.produto " +
                                "WHERE p.id = :id",
                        Pedido.class
                )
                .setParameter("id", id)
                .getResultStream()
                .findFirst()
                .orElse(null);
    }

    public PageResult<Pedido> buscarPaginado(
            StatusPedido status,
            Long usuarioId,
            PageRequest pageRequest
    ) {
        StringBuilder where = new StringBuilder(" WHERE 1=1");
        Map<String, Object> params = new LinkedHashMap<>();

        if (status != null) {
            where.append(" AND p.statusPedido = :status");
            params.put("status", status);
        }
        if (usuarioId != null) {
            where.append(" AND p.usuario.id = :usuarioId");
            params.put("usuarioId", usuarioId);
        }

        TypedQuery<Long> countQuery = getEntityManager().createQuery(
                "SELECT COUNT(p) FROM Pedido p" + where, Long.class
        );
        params.forEach(countQuery::setParameter);
        long total = countQuery.getSingleResult();
        if (total == 0) {
            return new PageResult<>(List.of(), 0L);
        }

        // Etapa 1: paginar apenas IDs no banco (evita HHH90003004 em @OneToMany)
        TypedQuery<Long> idsQuery = getEntityManager().createQuery(
                "SELECT p.id FROM Pedido p" + where + pageRequest.orderByClause(), Long.class
        );
        params.forEach(idsQuery::setParameter);
        idsQuery.setFirstResult(pageRequest.offset());
        idsQuery.setMaxResults(pageRequest.size());
        List<Long> ids = idsQuery.getResultList();
        if (ids.isEmpty()) {
            return new PageResult<>(List.of(), total);
        }

        // Etapa 2: buscar os pedidos da página com usuario, itens e produto em 1 query
        List<Pedido> carregados = getEntityManager().createQuery(
                        "SELECT DISTINCT p FROM Pedido p " +
                                "JOIN FETCH p.usuario " +
                                "LEFT JOIN FETCH p.itens i " +
                                "LEFT JOIN FETCH i.produto " +
                                "WHERE p.id IN :ids",
                        Pedido.class
                )
                .setParameter("ids", ids)
                .getResultList();

        return new PageResult<>(reordenarPorIds(carregados, ids), total);
    }

    public List<Pedido> findExpiradosAntesDe(LocalDateTime limite) {
        return getEntityManager().createQuery(
                        "SELECT DISTINCT p FROM Pedido p " +
                                "LEFT JOIN FETCH p.itens i " +
                                "LEFT JOIN FETCH i.produto " +
                                "WHERE p.statusPedido IN :statuses AND p.dataPedido < :limite",
                        Pedido.class
                )
                .setParameter("statuses", List.of(StatusPedido.PENDENTE, StatusPedido.AGUARDANDO_PAGAMENTO))
                .setParameter("limite", limite)
                .getResultList();
    }

    static List<Pedido> reordenarPorIds(List<Pedido> entidades, List<Long> idsOrdenados) {
        Map<Long, Pedido> porId = new LinkedHashMap<>();
        for (Pedido p : entidades) {
            porId.put(p.getId(), p);
        }
        List<Pedido> resultado = new ArrayList<>(idsOrdenados.size());
        for (Long id : idsOrdenados) {
            Pedido p = porId.get(id);
            if (p != null) {
                resultado.add(p);
            }
        }
        return resultado;
    }
}
