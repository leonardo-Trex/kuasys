package br.unitins.service;

import br.unitins.dto.endereco.EnderecoCreateDTO;
import br.unitins.dto.endereco.EnderecoResponseDTO;
import br.unitins.mapper.EnderecoMapper;
import br.unitins.model.BaseEntity;
import br.unitins.model.Endereco;
import br.unitins.model.Usuario;
import br.unitins.repository.EnderecoRepository;
import br.unitins.security.CurrentUserService;
import jakarta.ws.rs.ForbiddenException;
import jakarta.ws.rs.NotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EnderecoServiceOwnershipTest {

    @InjectMocks
    EnderecoServiceImpl service;

    @Mock
    EnderecoRepository repository;

    @Mock
    EnderecoMapper mapper;

    @Mock
    CurrentUserService currentUserService;

    @Test
    void findById_deveRetornarEnderecoQuandoDonoOuAdmin() {
        Usuario joao = novoUsuario(1L, "kc-joao");
        Endereco endereco = novoEndereco(10L, joao);
        EnderecoResponseDTO dto = novaResposta(10L, 1L);

        when(repository.findById(10L)).thenReturn(endereco);
        doNothing().when(currentUserService).assertOwnerOrAdmin(joao);
        when(mapper.toResponseDTO(endereco)).thenReturn(dto);

        EnderecoResponseDTO resultado = service.findById(10L);

        assertSame(dto, resultado);
        verify(currentUserService).assertOwnerOrAdmin(joao);
    }

    @Test
    void findById_deveLancarForbiddenQuandoDeOutroUsuario() {
        Usuario maria = novoUsuario(2L, "kc-maria");
        Endereco endereco = novoEndereco(20L, maria);

        when(repository.findById(20L)).thenReturn(endereco);
        doThrow(new ForbiddenException()).when(currentUserService).assertOwnerOrAdmin(maria);

        assertThrows(ForbiddenException.class, () -> service.findById(20L));
        verify(mapper, never()).toResponseDTO(endereco);
    }

    @Test
    void findById_deveLancarNotFoundQuandoInexistente() {
        when(repository.findById(999L)).thenReturn(null);

        assertThrows(NotFoundException.class, () -> service.findById(999L));
    }

    @Test
    void findByUsuarioId_deveValidarOwnershipAntesDeConsultar() {
        doThrow(new ForbiddenException()).when(currentUserService).assertOwnerOrAdminByUsuarioId(2L);

        assertThrows(ForbiddenException.class, () -> service.findByUsuarioId(2L));
        verify(repository, never()).findByUsuarioId(2L);
    }

    @Test
    void findByUsuarioAutenticado_deveRetornarApenasEnderecosDoUsuarioLogado() {
        Usuario joao = novoUsuario(1L, "kc-joao");
        Endereco endereco = novoEndereco(10L, joao);
        EnderecoResponseDTO dto = novaResposta(10L, 1L);

        when(currentUserService.getUsuarioAutenticado()).thenReturn(joao);
        when(repository.findByUsuarioId(1L)).thenReturn(List.of(endereco));
        when(mapper.toResponseDTO(List.of(endereco))).thenReturn(List.of(dto));

        List<EnderecoResponseDTO> resultado = service.findByUsuarioAutenticado();

        assertEquals(List.of(dto), resultado);
    }

    @Test
    void create_deveVincularAoUsuarioAutenticadoEDefinirPrincipalNoPrimeiroEndereco() {
        Usuario joao = novoUsuario(1L, "kc-joao");
        EnderecoCreateDTO dto = novoCreateDTO();
        Endereco endereco = new Endereco();
        EnderecoResponseDTO resposta = novaResposta(10L, 1L);

        when(currentUserService.getUsuarioAutenticado()).thenReturn(joao);
        when(mapper.toEntity(dto)).thenReturn(endereco);
        when(repository.findByUsuarioId(1L)).thenReturn(List.of());
        when(mapper.toResponseDTO(endereco)).thenReturn(resposta);

        EnderecoResponseDTO resultado = service.create(dto);

        assertSame(resposta, resultado);
        assertSame(joao, endereco.getUsuario());
        assertTrue(endereco.getPrincipal());
        verify(repository).persist(endereco);
    }

    @Test
    void create_deveDefinirPrincipalFalseQuandoUsuarioJaPossuiEndereco() {
        Usuario joao = novoUsuario(1L, "kc-joao");
        EnderecoCreateDTO dto = novoCreateDTO();
        Endereco endereco = new Endereco();

        when(currentUserService.getUsuarioAutenticado()).thenReturn(joao);
        when(mapper.toEntity(dto)).thenReturn(endereco);
        when(repository.findByUsuarioId(1L)).thenReturn(List.of(new Endereco()));

        service.create(dto);

        assertSame(joao, endereco.getUsuario());
        assertFalse(endereco.getPrincipal());
        verify(repository).persist(endereco);
    }

    @Test
    void update_deveAtualizarQuandoForDono() {
        Usuario joao = novoUsuario(1L, "kc-joao");
        Endereco endereco = novoEndereco(10L, joao);
        EnderecoCreateDTO dto = novoCreateDTO();

        when(repository.findById(10L)).thenReturn(endereco);
        doNothing().when(currentUserService).assertOwnerOrAdmin(joao);

        service.update(10L, dto);

        assertEquals("Rua Nova", endereco.getLogradouro());
        assertEquals("Palmas", endereco.getCidade());
        verify(currentUserService).assertOwnerOrAdmin(joao);
    }

    @Test
    void update_deveLancarForbiddenSemAlterarQuandoDeOutroUsuario() {
        Usuario maria = novoUsuario(2L, "kc-maria");
        Endereco endereco = novoEndereco(20L, maria);
        endereco.setLogradouro("Rua Original");

        when(repository.findById(20L)).thenReturn(endereco);
        doThrow(new ForbiddenException()).when(currentUserService).assertOwnerOrAdmin(maria);

        assertThrows(ForbiddenException.class, () -> service.update(20L, novoCreateDTO()));
        assertEquals("Rua Original", endereco.getLogradouro());
    }

    @Test
    void definirPrincipal_deveDesmarcarAnteriorEMarcarNovo() {
        Usuario joao = novoUsuario(1L, "kc-joao");
        Endereco primeiro = novoEndereco(10L, joao);
        primeiro.setPrincipal(true);
        Endereco segundo = novoEndereco(11L, joao);
        segundo.setPrincipal(false);

        when(repository.findById(11L)).thenReturn(segundo);
        doNothing().when(currentUserService).assertOwnerOrAdmin(joao);
        when(repository.findByUsuarioId(1L)).thenReturn(List.of(primeiro, segundo));

        service.definirPrincipal(11L);

        assertFalse(primeiro.getPrincipal());
        assertTrue(segundo.getPrincipal());
    }

    @Test
    void delete_deveRemoverEReelegerOutroEnderecoComoPrincipal() {
        Usuario joao = novoUsuario(1L, "kc-joao");
        Endereco primeiro = novoEndereco(10L, joao);
        primeiro.setPrincipal(true);
        Endereco segundo = novoEndereco(11L, joao);
        segundo.setPrincipal(false);

        when(repository.findById(10L)).thenReturn(primeiro);
        doNothing().when(currentUserService).assertOwnerOrAdmin(joao);
        when(repository.findByUsuarioId(1L)).thenReturn(List.of(segundo));

        service.delete(10L);

        verify(repository).delete(primeiro);
        assertTrue(segundo.getPrincipal());
    }

    @Test
    void definirPrincipalEDelete_devemLancarNotFoundEForbiddenQuandoAdequado() {
        when(repository.findById(999L)).thenReturn(null);
        assertThrows(NotFoundException.class, () -> service.definirPrincipal(999L));
        assertThrows(NotFoundException.class, () -> service.delete(999L));

        Usuario maria = novoUsuario(2L, "kc-maria");
        Endereco enderecoMaria = novoEndereco(20L, maria);
        when(repository.findById(20L)).thenReturn(enderecoMaria);
        doThrow(new ForbiddenException()).when(currentUserService).assertOwnerOrAdmin(maria);
        assertThrows(ForbiddenException.class, () -> service.definirPrincipal(20L));
        assertThrows(ForbiddenException.class, () -> service.delete(20L));
    }

    private static EnderecoCreateDTO novoCreateDTO() {
        return new EnderecoCreateDTO("Rua Nova", "100", "Casa", "Centro", "Palmas", "TO", "77000-000");
    }

    private static EnderecoResponseDTO novaResposta(Long id, Long usuarioId) {
        return new EnderecoResponseDTO(id, "Rua Nova", "100", "Casa", "Centro", "Palmas", "TO", "77000-000", true, usuarioId);
    }

    private static Endereco novoEndereco(Long id, Usuario usuario) {
        Endereco endereco = new Endereco();
        usuario.addEndereco(endereco);
        setId(endereco, id);
        return endereco;
    }

    private static Usuario novoUsuario(Long id, String keycloakId) {
        Usuario usuario = new Usuario(keycloakId);
        setId(usuario, id);
        return usuario;
    }

    private static void setId(BaseEntity entity, Long id) {
        try {
            Field idField = BaseEntity.class.getDeclaredField("id");
            idField.setAccessible(true);
            idField.set(entity, id);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }
}
