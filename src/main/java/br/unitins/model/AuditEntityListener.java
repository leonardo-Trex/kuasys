package br.unitins.model;

import br.unitins.security.CurrentUserService;
import io.quarkus.arc.Arc;
import io.quarkus.arc.ArcContainer;
import io.quarkus.arc.InstanceHandle;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;

public class AuditEntityListener {

    public static final String SYSTEM_ACTOR = "system";

    @PrePersist
    public void prePersist(BaseEntity entity) {
        aplicarCriacao(entity, resolveCurrentActor());
    }

    @PreUpdate
    public void preUpdate(BaseEntity entity) {
        aplicarAtualizacao(entity, resolveCurrentActor());
    }

    void aplicarCriacao(BaseEntity entity, String actor) {
        String resolved = normalizarAtor(actor);
        if (entity.getCriadoPor() == null || entity.getCriadoPor().isBlank() || SYSTEM_ACTOR.equals(entity.getCriadoPor())) {
            entity.definirCriadoPor(resolved);
        }
        entity.definirAtualizadoPor(resolved);
    }

    void aplicarAtualizacao(BaseEntity entity, String actor) {
        entity.definirAtualizadoPor(normalizarAtor(actor));
    }

    static String resolveCurrentActor() {
        try {
            ArcContainer container = Arc.container();
            if (container != null) {
                InstanceHandle<CurrentUserService> handle = container.instance(CurrentUserService.class);
                if (handle.isAvailable()) {
                    return normalizarAtor(handle.get().getCurrentActor());
                }
            }
        } catch (RuntimeException ignored) {
            // Contexto sem CDI ativo ou fora de requisição HTTP (ex.: scheduler ou teste unitário puro)
        }
        return SYSTEM_ACTOR;
    }

    private static String normalizarAtor(String actor) {
        return (actor == null || actor.isBlank()) ? SYSTEM_ACTOR : actor.trim();
    }
}
