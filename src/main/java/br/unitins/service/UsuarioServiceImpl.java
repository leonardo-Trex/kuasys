package br.unitins.service;

import br.unitins.dto.usuario.UsuarioCreateDTO;
import br.unitins.dto.usuario.UsuarioResponseDTO;
import br.unitins.exceptions.ConflictException;
import br.unitins.mapper.UsuarioMapper;
import br.unitins.model.Usuario;
import br.unitins.model.enums.Perfil;
import br.unitins.repository.UsuarioRepository;
import br.unitins.security.CurrentUserService;
import br.unitins.service.interfaces.KeycloakService;
import br.unitins.service.interfaces.UsuarioService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;

import java.util.List;

@ApplicationScoped
public class UsuarioServiceImpl implements UsuarioService {

    @Inject
    UsuarioRepository repository;

    @Inject
    UsuarioMapper mapper;

    @Inject
    CurrentUserService currentUserService;

    @Inject
    KeycloakService keycloakService;

    @Override
    public List<UsuarioResponseDTO> findAll() {

        List<Usuario> lista = repository.findAll().list();
        return mapper.toResponseDTO(lista);
    }

    @Override
    public UsuarioResponseDTO findById(Long id) {

        Usuario u = repository.findById(id);
        if (u == null) {
            throw new NotFoundException("Usuário não encontrado.");
        }
        return mapper.toResponseDTO(u);
    }

    @Override
    public List<UsuarioResponseDTO> findByNome(String nome) {

        List<Usuario> usuarios = repository.findByNome(nome).list();
        return mapper.toResponseDTO(usuarios);
    }

    @Override
    public UsuarioResponseDTO findByEmail(String email) {

        Usuario u = repository.findByEmail(email);
        if (u == null) {
            throw new NotFoundException("Usuário não encontrado para o e-mail informado.");
        }
        return mapper.toResponseDTO(u);
    }

    @Override
    @Transactional
    public UsuarioResponseDTO create(UsuarioCreateDTO dto) {
        if (repository.findByEmail(dto.email()) != null) {
            throw new ConflictException("Já existe um usuário cadastrado com o e-mail informado.");
        }
        if (repository.findByCpf(dto.cpf()) != null) {
            throw new ConflictException("Já existe um usuário cadastrado com o CPF informado.");
        }

        String keycloakId = keycloakService.cadastrarUsuario(dto.email(), dto.senha(), Perfil.USUARIO);
        try {
            Usuario u = mapper.toEntity(dto, keycloakId);
            repository.persistAndFlush(u);
            return mapper.toResponseDTO(u);
        } catch (RuntimeException e) {
            keycloakService.deletarUsuario(keycloakId);
            throw e;
        }
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Usuario u = repository.findById(id);
        if (u == null) {
            throw new NotFoundException("Usuário não encontrado.");
        }
        String keycloakId = u.getKeycloakId();
        repository.delete(u);
        repository.flush();
        if (keycloakId != null && !keycloakId.isBlank()) {
            keycloakService.deletarUsuario(keycloakId);
        }
    }

    @Override
    public UsuarioResponseDTO findAuthenticatedUser() {
        Usuario u = currentUserService.getUsuarioAutenticado();
        return mapper.toResponseDTO(u);
    }
}
