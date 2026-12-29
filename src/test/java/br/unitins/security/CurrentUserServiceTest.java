package br.unitins.security;

import br.unitins.model.BaseEntity;
import br.unitins.model.Usuario;
import br.unitins.repository.UsuarioRepository;
import io.quarkus.security.identity.SecurityIdentity;
import jakarta.ws.rs.ForbiddenException;
import jakarta.ws.rs.NotAuthorizedException;
import jakarta.ws.rs.NotFoundException;
import org.eclipse.microprofile.jwt.JsonWebToken;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.security.Principal;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CurrentUserServiceTest {

    @InjectMocks
    CurrentUserService currentUserService;

    @Mock
    SecurityIdentity securityIdentity;

    @Mock
    UsuarioRepository usuarioRepository;

    @Test
    void getKeycloakId_deveUsarSubjectQuandoPrincipalForJsonWebToken() {
        JsonWebToken jwt = mock(JsonWebToken.class);
        when(securityIdentity.isAnonymous()).thenReturn(false);
        when(securityIdentity.getPrincipal()).thenReturn(jwt);
        when(jwt.getSubject()).thenReturn("kc-uuid-123");

        assertEquals("kc-uuid-123", currentUserService.getKeycloakId());
    }

    @Test
    void getKeycloakId_deveUsarNameQuandoPrincipalNaoForJsonWebToken() {
        Principal principal = () -> "kc-usr-0001";
        when(securityIdentity.isAnonymous()).thenReturn(false);
        when(securityIdentity.getPrincipal()).thenReturn(principal);

        assertEquals("kc-usr-0001", currentUserService.getKeycloakId());
    }

    @Test
    void getKeycloakId_deveLancarNotAuthorizedQuandoAnonimo() {
        when(securityIdentity.isAnonymous()).thenReturn(true);

        assertThrows(NotAuthorizedException.class, () -> currentUserService.getKeycloakId());
    }

    @Test
    void getUsuarioAutenticado_deveRetornarUsuarioQuandoEncontrado() {
        Principal principal = () -> "kc-usr-0001";
        Usuario joao = novoUsuario(1L, "kc-usr-0001");
        when(securityIdentity.isAnonymous()).thenReturn(false);
        when(securityIdentity.getPrincipal()).thenReturn(principal);
        when(usuarioRepository.findByKeycloakId("kc-usr-0001")).thenReturn(joao);

        assertSame(joao, currentUserService.getUsuarioAutenticado());
    }

    @Test
    void getUsuarioAutenticado_deveLancarNotFoundQuandoNaoExistirNaBase() {
        Principal principal = () -> "kc-inexistente";
        when(securityIdentity.isAnonymous()).thenReturn(false);
        when(securityIdentity.getPrincipal()).thenReturn(principal);
        when(usuarioRepository.findByKeycloakId("kc-inexistente")).thenReturn(null);

        assertThrows(NotFoundException.class, () -> currentUserService.getUsuarioAutenticado());
    }

    @Test
    void assertOwnerOrAdmin_devePermitirQuandoForDono() {
        Principal principal = () -> "kc-joao";
        Usuario joao = novoUsuario(1L, "kc-joao");
        when(securityIdentity.hasRole(Roles.ADMIN)).thenReturn(false);
        when(securityIdentity.isAnonymous()).thenReturn(false);
        when(securityIdentity.getPrincipal()).thenReturn(principal);

        assertDoesNotThrow(() -> currentUserService.assertOwnerOrAdmin(joao));
    }

    @Test
    void assertOwnerOrAdmin_devePermitirQuandoForAdminMesmoDeOutroUsuario() {
        Usuario maria = novoUsuario(2L, "kc-maria");
        when(securityIdentity.hasRole(Roles.ADMIN)).thenReturn(true);

        assertDoesNotThrow(() -> currentUserService.assertOwnerOrAdmin(maria));
    }

    @Test
    void assertOwnerOrAdmin_deveLancarForbiddenQuandoUsuarioAcessarRecursoDeTerceiro() {
        Principal principal = () -> "kc-joao";
        Usuario maria = novoUsuario(2L, "kc-maria");
        when(securityIdentity.hasRole(Roles.ADMIN)).thenReturn(false);
        when(securityIdentity.isAnonymous()).thenReturn(false);
        when(securityIdentity.getPrincipal()).thenReturn(principal);

        assertThrows(ForbiddenException.class, () -> currentUserService.assertOwnerOrAdmin(maria));
    }

    @Test
    void assertOwnerOrAdminByUsuarioId_devePermitirProprioIdERejeitarOutroId() {
        Principal principal = () -> "kc-joao";
        Usuario joao = novoUsuario(1L, "kc-joao");
        when(securityIdentity.hasRole(Roles.ADMIN)).thenReturn(false);
        when(securityIdentity.isAnonymous()).thenReturn(false);
        when(securityIdentity.getPrincipal()).thenReturn(principal);
        when(usuarioRepository.findByKeycloakId("kc-joao")).thenReturn(joao);

        assertDoesNotThrow(() -> currentUserService.assertOwnerOrAdminByUsuarioId(1L));
        assertThrows(ForbiddenException.class, () -> currentUserService.assertOwnerOrAdminByUsuarioId(2L));
    }

    @Test
    void assertOwnerOrAdminByUsuarioId_devePermitirQualquerIdQuandoAdmin() {
        when(securityIdentity.hasRole(Roles.ADMIN)).thenReturn(true);

        assertDoesNotThrow(() -> currentUserService.assertOwnerOrAdminByUsuarioId(99L));
    }

    private static Usuario novoUsuario(Long id, String keycloakId) {
        Usuario usuario = new Usuario(keycloakId, "Usuário " + id, "user" + id + "@email.com", "111.222.333-0" + id, null);
        try {
            Field idField = BaseEntity.class.getDeclaredField("id");
            idField.setAccessible(true);
            idField.set(usuario, id);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
        return usuario;
    }
}
