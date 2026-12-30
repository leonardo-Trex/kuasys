package br.unitins.service;

import br.unitins.exceptions.ValidationException;
import br.unitins.model.enums.Perfil;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.resource.RealmResource;
import org.keycloak.admin.client.resource.RoleMappingResource;
import org.keycloak.admin.client.resource.RoleResource;
import org.keycloak.admin.client.resource.RoleScopeResource;
import org.keycloak.admin.client.resource.RolesResource;
import org.keycloak.admin.client.resource.UserResource;
import org.keycloak.admin.client.resource.UsersResource;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.RoleRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.net.URI;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class KeycloakServiceTest {

    @InjectMocks
    KeycloakServiceImpl service;

    @Mock
    Keycloak keycloak;

    @Mock
    RealmResource realmResource;

    @Mock
    UsersResource usersResource;

    @Mock
    UserResource userResource;

    @Mock
    RolesResource rolesResource;

    @Mock
    RoleResource roleResource;

    @Mock
    RoleResource lowerRoleResource;

    @Mock
    RoleMappingResource roleMappingResource;

    @Mock
    RoleScopeResource roleScopeResource;

    @BeforeEach
    void setup() {
        service.realm = "kuasys-realm";
        lenient().when(keycloak.realm("kuasys-realm")).thenReturn(realmResource);
        lenient().when(realmResource.users()).thenReturn(usersResource);
        lenient().when(realmResource.roles()).thenReturn(rolesResource);
        lenient().when(usersResource.get(any())).thenReturn(userResource);
        lenient().when(userResource.roles()).thenReturn(roleMappingResource);
        lenient().when(roleMappingResource.realmLevel()).thenReturn(roleScopeResource);
    }

    @Test
    void cadastrarUsuario_deveCriarUsuarioEAtribuirRoleDoPerfil() {
        Response created = Response.created(URI.create("http://localhost:8080/admin/realms/kuasys-realm/users/kc-uuid-001")).build();
        RoleRepresentation roleRep = new RoleRepresentation();
        roleRep.setName("user");

        when(usersResource.create(any(UserRepresentation.class))).thenReturn(created);
        when(rolesResource.get("user")).thenReturn(roleResource);
        when(roleResource.toRepresentation()).thenReturn(roleRep);

        String id = service.cadastrarUsuario("joao@email.com", "SenhaForte123", Perfil.USUARIO);

        assertEquals("kc-uuid-001", id);
        verify(roleScopeResource).add(List.of(roleRep));
    }

    @Test
    void cadastrarUsuario_deveValidarEntradasETratarErrosDoKeycloak() {
        assertThrows(ValidationException.class, () -> service.cadastrarUsuario(" ", "Senha123", Perfil.USUARIO));
        assertThrows(ValidationException.class, () -> service.cadastrarUsuario("a@b.com", "", Perfil.USUARIO));

        when(usersResource.create(any(UserRepresentation.class)))
                .thenReturn(Response.status(Response.Status.CONFLICT).build());
        assertThrows(ValidationException.class, () -> service.cadastrarUsuario("a@b.com", "Senha123", "user"));

        when(usersResource.create(any(UserRepresentation.class)))
                .thenReturn(Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity("erro interno").build());
        assertThrows(ValidationException.class, () -> service.cadastrarUsuario("a@b.com", "Senha123", "user"));

        when(usersResource.create(any(UserRepresentation.class))).thenThrow(new WebApplicationException("offline"));
        assertThrows(ValidationException.class, () -> service.cadastrarUsuario("a@b.com", "Senha123", "user"));
    }

    @Test
    void atribuirRole_deveUsarFallbackLowercaseETratarRoleAusenteOuVazia() {
        service.atribuirRole("kc-1", " ");
        verify(roleScopeResource, never()).add(anyList());

        RoleRepresentation roleRep = new RoleRepresentation();
        roleRep.setName("admin");
        when(rolesResource.get("ADMIN")).thenReturn(roleResource);
        when(roleResource.toRepresentation()).thenThrow(new NotFoundException());
        when(rolesResource.get("admin")).thenReturn(lowerRoleResource);
        when(lowerRoleResource.toRepresentation()).thenReturn(roleRep);

        service.atribuirRole("kc-1", "ADMIN");
        verify(roleScopeResource).add(List.of(roleRep));

        when(lowerRoleResource.toRepresentation()).thenThrow(new NotFoundException());
        assertThrows(ValidationException.class, () -> service.atribuirRole("kc-1", "ADMIN"));
    }

    @Test
    void atualizarSenhaDeletarEBuscas_devemFuncionarCorretamente() {
        assertThrows(ValidationException.class, () -> service.atualizarSenha("kc-1", ""));
        service.atualizarSenha("kc-1", "NovaSenha123");
        verify(userResource).resetPassword(any(CredentialRepresentation.class));

        when(usersResource.delete("kc-1")).thenReturn(Response.noContent().build());
        assertDoesNotThrow(() -> service.deletarUsuario("kc-1"));

        when(usersResource.delete("kc-erro")).thenReturn(Response.serverError().build());
        assertDoesNotThrow(() -> service.deletarUsuario("kc-erro"));

        UserRepresentation userRep = new UserRepresentation();
        userRep.setId("kc-1");
        when(userResource.toRepresentation()).thenReturn(userRep);
        assertSame(userRep, service.findById("kc-1"));

        when(userResource.toRepresentation()).thenThrow(new NotFoundException());
        assertNull(service.findById("kc-inexistente"));

        when(usersResource.searchByEmail("joao@email.com", true)).thenReturn(List.of(userRep));
        assertSame(userRep, service.findByEmail("joao@email.com"));

        when(usersResource.searchByEmail("nao@existe.com", true)).thenReturn(List.of());
        assertNull(service.findByEmail("nao@existe.com"));
    }
}
