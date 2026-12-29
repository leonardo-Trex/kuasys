package br.unitins.service;

import br.unitins.dto.usuario.UsuarioCreateDTO;
import br.unitins.dto.usuario.UsuarioResponseDTO;
import br.unitins.exceptions.ConflictException;
import br.unitins.mapper.UsuarioMapper;
import br.unitins.model.Usuario;
import br.unitins.model.enums.Perfil;
import br.unitins.repository.UsuarioRepository;
import br.unitins.service.interfaces.KeycloakService;
import jakarta.ws.rs.NotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @InjectMocks
    UsuarioServiceImpl service;

    @Mock
    UsuarioRepository repository;

    @Mock
    UsuarioMapper mapper;

    @Mock
    KeycloakService keycloakService;

    @Test
    void create_deveCriarNoKeycloakEPersistirLocalmente() {
        UsuarioCreateDTO dto = novoCreateDTO();
        Usuario usuario = novoUsuario("kc-123");
        UsuarioResponseDTO resposta = new UsuarioResponseDTO(1L, dto.nome(), dto.email(), true, dto.cpf(), dto.telefone());

        when(repository.findByEmail(dto.email())).thenReturn(null);
        when(repository.findByCpf(dto.cpf())).thenReturn(null);
        when(keycloakService.cadastrarUsuario(dto.email(), dto.senha(), Perfil.USUARIO)).thenReturn("kc-123");
        when(mapper.toEntity(dto, "kc-123")).thenReturn(usuario);
        when(mapper.toResponseDTO(usuario)).thenReturn(resposta);

        UsuarioResponseDTO resultado = service.create(dto);

        assertSame(resposta, resultado);
        verify(repository).persistAndFlush(usuario);
        verify(keycloakService, never()).deletarUsuario(any());
    }

    @Test
    void create_deveExecutarRollbackNoKeycloakQuandoPersistenciaLocalFalhar() {
        UsuarioCreateDTO dto = novoCreateDTO();
        Usuario usuario = novoUsuario("kc-rollback");

        when(repository.findByEmail(dto.email())).thenReturn(null);
        when(repository.findByCpf(dto.cpf())).thenReturn(null);
        when(keycloakService.cadastrarUsuario(dto.email(), dto.senha(), Perfil.USUARIO)).thenReturn("kc-rollback");
        when(mapper.toEntity(dto, "kc-rollback")).thenReturn(usuario);
        doThrow(new RuntimeException("Erro no banco")).when(repository).persistAndFlush(usuario);

        assertThrows(RuntimeException.class, () -> service.create(dto));
        verify(keycloakService).deletarUsuario("kc-rollback");
    }

    @Test
    void create_deveLancarConflictQuandoEmailOuCpfJaExistir() {
        UsuarioCreateDTO dto = novoCreateDTO();
        when(repository.findByEmail(dto.email())).thenReturn(novoUsuario("kc-existente"));

        assertThrows(ConflictException.class, () -> service.create(dto));
        verify(keycloakService, never()).cadastrarUsuario(any(), any(), any(Perfil.class));
    }

    @Test
    void delete_deveDeletarNoBancoENoKeycloak() {
        Usuario usuario = novoUsuario("kc-delete");
        when(repository.findById(5L)).thenReturn(usuario);

        service.delete(5L);

        verify(repository).delete(usuario);
        verify(repository).flush();
        verify(keycloakService).deletarUsuario("kc-delete");
    }

    @Test
    void findByIdFindByEmailEDelete_devemLancarNotFoundQuandoNaoEncontrado() {
        when(repository.findById(99L)).thenReturn(null);
        when(repository.findByEmail("nao@existe.com")).thenReturn(null);

        assertThrows(NotFoundException.class, () -> service.findById(99L));
        assertThrows(NotFoundException.class, () -> service.findByEmail("nao@existe.com"));
        assertThrows(NotFoundException.class, () -> service.delete(99L));
    }

    private static UsuarioCreateDTO novoCreateDTO() {
        return new UsuarioCreateDTO("João Silva", "joao@email.com", "529.982.247-25", "(63) 99999-0000", "SenhaForte123");
    }

    private static Usuario novoUsuario(String keycloakId) {
        return new Usuario(keycloakId, "João Silva", "joao@email.com", "529.982.247-25", "(63) 99999-0000");
    }
}
