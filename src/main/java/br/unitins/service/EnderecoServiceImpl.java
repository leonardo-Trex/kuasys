package br.unitins.service;

import br.unitins.dto.common.PageRequest;
import br.unitins.dto.common.PageResponseDTO;
import br.unitins.dto.endereco.EnderecoCreateDTO;
import br.unitins.dto.endereco.EnderecoResponseDTO;
import br.unitins.mapper.EnderecoMapper;
import br.unitins.model.Endereco;
import br.unitins.model.Usuario;
import br.unitins.repository.EnderecoRepository;
import br.unitins.repository.common.PageResult;
import br.unitins.security.CurrentUserService;
import br.unitins.service.interfaces.EnderecoService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;

import java.util.List;
import java.util.Map;

@ApplicationScoped
public class EnderecoServiceImpl implements EnderecoService {

    private static final Map<String, String> SORT_FIELDS = Map.of(
            "id", "e.id",
            "principal", "e.principal",
            "cidade", "e.cidade",
            "estado", "e.estado",
            "dataCadastro", "e.dataCadastro"
    );

    @Inject
    EnderecoRepository repository;

    @Inject
    EnderecoMapper mapper;

    @Inject
    CurrentUserService currentUserService;

    @Override
    public PageResponseDTO<EnderecoResponseDTO> findAll(
            Long usuarioId,
            String cidade,
            String estado,
            int page,
            int size,
            String sort,
            String direction
    ) {
        PageRequest pageRequest = PageRequest.of(page, size, sort, direction, SORT_FIELDS, "id");
        PageResult<Endereco> resultado = repository.buscarPaginado(usuarioId, cidade, estado, pageRequest);
        return PageResponseDTO.of(
                mapper.toResponseDTO(resultado.items()),
                pageRequest.page(),
                pageRequest.size(),
                resultado.totalElements()
        );
    }

    @Override
    public EnderecoResponseDTO findById(Long id) {

        Endereco e = repository.findByIdComUsuario(id);
        if (e == null) {
            throw new NotFoundException("Endereço não encontrado.");
        }
        currentUserService.assertOwnerOrAdmin(e.getUsuario());
        return mapper.toResponseDTO(e);
    }

    @Override
    public PageResponseDTO<EnderecoResponseDTO> findByUsuarioId(
            Long id,
            int page,
            int size,
            String sort,
            String direction
    ) {
        currentUserService.assertOwnerOrAdminByUsuarioId(id);
        PageRequest pageRequest = PageRequest.of(page, size, sort, direction, SORT_FIELDS, "id");
        PageResult<Endereco> resultado = repository.buscarPaginado(id, null, null, pageRequest);
        return PageResponseDTO.of(
                mapper.toResponseDTO(resultado.items()),
                pageRequest.page(),
                pageRequest.size(),
                resultado.totalElements()
        );
    }

    @Override
    public PageResponseDTO<EnderecoResponseDTO> findByUsuarioAutenticado(
            int page,
            int size,
            String sort,
            String direction
    ) {
        Usuario usuario = currentUserService.getUsuarioAutenticado();
        PageRequest pageRequest = PageRequest.of(page, size, sort, direction, SORT_FIELDS, "id");
        PageResult<Endereco> resultado = repository.buscarPaginado(usuario.getId(), null, null, pageRequest);
        return PageResponseDTO.of(
                mapper.toResponseDTO(resultado.items()),
                pageRequest.page(),
                pageRequest.size(),
                resultado.totalElements()
        );
    }

    @Override
    @Transactional
    public EnderecoResponseDTO create(EnderecoCreateDTO dto) {

        Usuario usuario = currentUserService.getUsuarioAutenticado();
        boolean principal = repository.findByUsuarioId(usuario.getId()).isEmpty();
        Endereco e = new Endereco(
                dto.logradouro(),
                dto.numero(),
                dto.complemento(),
                dto.bairro(),
                dto.cidade(),
                dto.estado(),
                dto.cep(),
                principal
        );
        usuario.addEndereco(e);
        repository.persist(e);
        return mapper.toResponseDTO(e);
    }

    @Override
    @Transactional
    public void update(Long id, EnderecoCreateDTO dto) {
        Endereco e = repository.findByIdComUsuario(id);
        if (e == null) {
            throw new NotFoundException("Endereço não encontrado.");
        }
        currentUserService.assertOwnerOrAdmin(e.getUsuario());

        e.atualizarDados(
                dto.logradouro(),
                dto.numero(),
                dto.complemento(),
                dto.bairro(),
                dto.cidade(),
                dto.estado(),
                dto.cep()
        );
    }

    @Override
    @Transactional
    public void definirPrincipal(Long id) {
        Endereco alvo = repository.findByIdComUsuario(id);
        if (alvo == null) {
            throw new NotFoundException("Endereço não encontrado.");
        }
        currentUserService.assertOwnerOrAdmin(alvo.getUsuario());

        List<Endereco> enderecosDoUsuario = repository.findByUsuarioId(alvo.getUsuario().getId());
        for (Endereco endereco : enderecosDoUsuario) {
            endereco.desmarcarComoPrincipal();
        }
        alvo.marcarComoPrincipal();
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Endereco alvo = repository.findByIdComUsuario(id);
        if (alvo == null) {
            throw new NotFoundException("Endereço não encontrado.");
        }
        currentUserService.assertOwnerOrAdmin(alvo.getUsuario());

        boolean eraPrincipal = Boolean.TRUE.equals(alvo.getPrincipal());
        Usuario proprietario = alvo.getUsuario();
        Long usuarioId = proprietario.getId();

        proprietario.removeEndereco(alvo);
        repository.delete(alvo);

        if (eraPrincipal) {
            List<Endereco> restantes = repository.findByUsuarioId(usuarioId);
            for (Endereco candidato : restantes) {
                if (candidato != alvo && !candidato.equals(alvo)) {
                    candidato.marcarComoPrincipal();
                    break;
                }
            }
        }
    }

}
