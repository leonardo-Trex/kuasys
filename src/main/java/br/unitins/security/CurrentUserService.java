package br.unitins.security;

import br.unitins.model.Usuario;
import br.unitins.repository.UsuarioRepository;
import io.quarkus.security.identity.SecurityIdentity;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.ForbiddenException;
import jakarta.ws.rs.NotAuthorizedException;
import jakarta.ws.rs.NotFoundException;
import org.eclipse.microprofile.jwt.JsonWebToken;

import java.security.Principal;

@ApplicationScoped
public class CurrentUserService {

    @Inject
    SecurityIdentity securityIdentity;

    @Inject
    UsuarioRepository usuarioRepository;

    public String getKeycloakId() {
        if (securityIdentity == null || securityIdentity.isAnonymous() || securityIdentity.getPrincipal() == null) {
            throw new NotAuthorizedException("Usuário não autenticado.");
        }

        Principal principal = securityIdentity.getPrincipal();
        if (principal instanceof JsonWebToken jwt && jwt.getSubject() != null && !jwt.getSubject().isBlank()) {
            return jwt.getSubject();
        }

        String name = principal.getName();
        if (name == null || name.isBlank()) {
            throw new NotAuthorizedException("Identidade do usuário não encontrada no token.");
        }
        return name;
    }

    public String getCurrentActor() {
        try {
            if (securityIdentity == null || securityIdentity.isAnonymous() || securityIdentity.getPrincipal() == null) {
                return "system";
            }
            return getKeycloakId();
        } catch (RuntimeException e) {
            return "system";
        }
    }

    public boolean isAdmin() {
        return securityIdentity != null && securityIdentity.hasRole(Roles.ADMIN);
    }

    public Usuario getUsuarioAutenticado() {
        String keycloakId = getKeycloakId();
        Usuario usuario = usuarioRepository.findByKeycloakId(keycloakId);
        if (usuario == null) {
            throw new NotFoundException("Usuário autenticado não encontrado na base de dados.");
        }
        return usuario;
    }

    public void assertOwnerOrAdmin(Usuario proprietario) {
        if (isAdmin()) {
            return;
        }
        String keycloakIdLogado = getKeycloakId();
        if (proprietario == null
                || proprietario.getKeycloakId() == null
                || !proprietario.getKeycloakId().equals(keycloakIdLogado)) {
            throw new ForbiddenException("Você não tem permissão para acessar este recurso.");
        }
    }

    public void assertOwnerOrAdminByUsuarioId(Long usuarioId) {
        if (isAdmin()) {
            return;
        }
        Usuario autenticado = getUsuarioAutenticado();
        if (usuarioId == null || !usuarioId.equals(autenticado.getId())) {
            throw new ForbiddenException("Você não tem permissão para acessar recursos de outro usuário.");
        }
    }
}
