package br.unitins.service;

import br.unitins.dto.common.PageRequest;
import br.unitins.dto.common.PageResponseDTO;
import br.unitins.dto.usuario.UsuarioCreateDTO;
import br.unitins.dto.usuario.UsuarioResponseDTO;
import br.unitins.exceptions.ConflictException;
import br.unitins.mapper.UsuarioMapper;
import br.unitins.model.Usuario;
import br.unitins.model.enums.Perfil;
import br.unitins.repository.UsuarioRepository;
import br.unitins.repository.common.PageResult;
import br.unitins.security.CurrentUserService;
import br.unitins.service.interfaces.KeycloakService;
import br.unitins.service.interfaces.UsuarioService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;

import java.util.Map;

@ApplicationScoped
public class UsuarioServiceImpl implements UsuarioService {

    private static final Map<String, String> SORT_FIELDS = Map.of(
            "id", "u.id",
            "nome", "u.nome",
            "email", "u.email",
            "dataCadastro", "u.dataCadastro"
    );

    @Inject
    UsuarioRepository repository;

    @Inject
    UsuarioMapper mapper;

    @Inject
    CurrentUserService currentUserService;

    @Inject
    KeycloakService keycloakService;

    @Override
    public PageResponseDTO<UsuarioResponseDTO> findAll(
            String nome,
            Boolean ativo,
            int page,
            int size,
            String sort,
            String direction
    ) {
        PageRequest pageRequest = PageRequest.of(page, size, sort, direction, SORT_FIELDS, "nome");
        PageResult<Usuario> resultado = repository.buscarPaginado(nome, ativo, pageRequest);
        return PageResponseDTO.of(
                mapper.toResponseDTO(resultado.items()),
                pageRequest.page(),
                pageRequest.size(),
                resultado.totalElements()
        );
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
