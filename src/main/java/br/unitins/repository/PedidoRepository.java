package br.unitins.repository;

import br.unitins.model.Pedido;
import br.unitins.model.enums.StatusPedido;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

import java.time.LocalDateTime;
import java.util.List;

@ApplicationScoped
public class PedidoRepository implements PanacheRepository<Pedido> {

    public List<Pedido> findByUsuarioId(Long id) {
        return find("usuario.id", id).list();
    }

    public List<Pedido> findExpiradosAntesDe(LocalDateTime limite) {
        return find(
                "statusPedido in ?1 and dataPedido < ?2",
                List.of(StatusPedido.PENDENTE, StatusPedido.AGUARDANDO_PAGAMENTO),
                limite
        ).list();
    }
}
