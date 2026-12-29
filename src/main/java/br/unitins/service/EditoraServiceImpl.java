package br.unitins.service;

import br.unitins.dto.common.PageRequest;
import br.unitins.dto.common.PageResponseDTO;
import br.unitins.dto.editora.EditoraCreateDTO;
import br.unitins.dto.editora.EditoraResponseDTO;
import br.unitins.mapper.EditoraMapper;
import br.unitins.model.Editora;
import br.unitins.repository.EditoraRepository;
import br.unitins.repository.common.PageResult;
import br.unitins.service.interfaces.EditoraService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;

import java.util.List;
import java.util.Map;

@ApplicationScoped
public class EditoraServiceImpl implements EditoraService {

    private static final Map<String, String> SORT_FIELDS = Map.of(
            "id", "e.id",
            "nome", "e.nome",
            "cnpj", "e.cnpj",
            "dataCadastro", "e.dataCadastro"
    );

    @Inject
    EditoraRepository repository;

    @Inject
    EditoraMapper mapper;

    @Override
    public PageResponseDTO<EditoraResponseDTO> findAll(
            String nome,
            int page,
            int size,
            String sort,
            String direction
    ) {
        PageRequest pageRequest = PageRequest.of(page, size, sort, direction, SORT_FIELDS, "nome");
        PageResult<Editora> resultado = repository.buscarPaginado(nome, pageRequest);
        List<EditoraResponseDTO> items = resultado.items().stream()
                .map(mapper::toResponseDTO)
                .toList();
        return PageResponseDTO.of(items, pageRequest.page(), pageRequest.size(), resultado.totalElements());
    }

    @Override
    public EditoraResponseDTO findById(Long id) {

        Editora e = repository.findById(id);
        if (e == null) {
            throw new NotFoundException("Editora não encontrada.");
        }
        return mapper.toResponseDTO(e);
    }

    @Override
    @Transactional
    public EditoraResponseDTO create(EditoraCreateDTO dto) {

        Editora e = new Editora(dto.nome(), dto.cnpj());
        repository.persist(e);
        return mapper.toResponseDTO(e);
    }

    @Override
    @Transactional
    public void update(Long id, EditoraCreateDTO dto) {
        Editora e = repository.findById(id);
        if (e == null) {
            throw new NotFoundException("Editora não encontrada.");
        }

        e.atualizar(dto.nome(), dto.cnpj());
    }

    @Override
    @Transactional
    public void delete(Long id) {

        if (!repository.deleteById(id)) {
            throw new NotFoundException("Editora não encontrada.");
        }
    }

}
