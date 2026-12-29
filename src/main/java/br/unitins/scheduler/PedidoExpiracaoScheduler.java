package br.unitins.scheduler;

import br.unitins.service.interfaces.PedidoService;
import io.quarkus.scheduler.Scheduled;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.jboss.logging.Logger;

import java.time.LocalDateTime;

@ApplicationScoped
public class PedidoExpiracaoScheduler {

    private static final Logger LOG = Logger.getLogger(PedidoExpiracaoScheduler.class);

    @Inject
    PedidoService pedidoService;

    @Scheduled(every = "{kuasys.pedido.expiracao.intervalo:15m}")
    public void cancelarPedidosExpirados() {
        LocalDateTime limite = LocalDateTime.now().minusHours(24);
        int cancelados = pedidoService.cancelarPedidosExpirados(limite);
        if (cancelados > 0) {
            LOG.infof("Cancelamento automático concluído: %d pedido(s) expirado(s) cancelado(s) com estorno de estoque.", cancelados);
        }
    }
}
