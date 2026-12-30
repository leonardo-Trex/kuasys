package br.unitins.model;

import br.unitins.model.enums.GeneroQuadrinho;
import br.unitins.security.CurrentUserService;
import io.quarkus.security.identity.SecurityIdentity;
import org.eclipse.microprofile.jwt.JsonWebToken;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuditEntityListenerTest {

    @InjectMocks
    CurrentUserService currentUserService;

    @Mock
    SecurityIdentity securityIdentity;

    @Test
    void currentUserService_getCurrentActorDeveRetornarSubjectOuSystem() {
        when(securityIdentity.isAnonymous()).thenReturn(true);
        assertEquals("system", currentUserService.getCurrentActor());

        JsonWebToken jwt = mock(JsonWebToken.class);
        when(securityIdentity.isAnonymous()).thenReturn(false);
        when(securityIdentity.getPrincipal()).thenReturn(jwt);
        when(jwt.getSubject()).thenReturn("kc-admin-01");
        assertEquals("kc-admin-01", currentUserService.getCurrentActor());
    }

    @Test
    void auditEntityListener_devePreencherCriadoPorEAtualizadoPorEPreservarCriadoPorNoUpdate() {
        AuditEntityListener listener = new AuditEntityListener();
        Quadrinho quadrinho = new Quadrinho("Watchmen", "Clássico", GeneroQuadrinho.ACAO);

        listener.aplicarCriacao(quadrinho, "kc-admin-01");
        assertEquals("kc-admin-01", quadrinho.getCriadoPor());
        assertEquals("kc-admin-01", quadrinho.getAtualizadoPor());

        listener.aplicarAtualizacao(quadrinho, "kc-editor-02");
        assertEquals("kc-admin-01", quadrinho.getCriadoPor());
        assertEquals("kc-editor-02", quadrinho.getAtualizadoPor());

        // Fallback seguro para "system" quando ator vier nulo/vazio
        listener.aplicarAtualizacao(quadrinho, " ");
        assertEquals("system", quadrinho.getAtualizadoPor());
    }
}
