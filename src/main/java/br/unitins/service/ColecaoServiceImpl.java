package br.unitins.service;

import br.unitins.dto.colecao.ColecaoCreateDTO;
import br.unitins.dto.colecao.ColecaoResponseDTO;
import br.unitins.dto.common.PageRequest;
import br.unitins.dto.common.PageResponseDTO;
import br.unitins.mapper.ColecaoMapper;
import br.unitins.model.Colecao;
import br.unitins.model.Editora;
import br.unitins.repository.ColecaoRepository;
import br.unitins.repository.EditoraRepository;
import br.unitins.repository.common.PageResult;
import br.unitins.service.interfaces.ColecaoService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;

import java.util.List;
import java.util.Map;

@ApplicationScoped
public class ColecaoServiceImpl implements ColecaoService {

    private static final Map<String, String> SORT_FIELDS = Map.of(
            "id", "c.id",
            "nome", "c.nome",
            "dataInicioPublicacao", "c.dataInicioPublicacao",
            "dataFimPublicacao", "c.dataFimPublicacao",
            "dataCadastro", "c.dataCadastro"
    );

    @Inject
    ColecaoRepository repository;

    @Inject
    EditoraRepository editoraRepository;

    @Inject
    ColecaoMapper mapper;

    @Override
    public PageResponseDTO<ColecaoResponseDTO> findAll(
            String nome,
            Long editoraId,
            Boolean completa,
            int page,
            int size,
            String sort,
            String direction
    ) {
        PageRequest pageRequest = PageRequest.of(page, size, sort, direction, SORT_FIELDS, "nome");
        PageResult<Colecao> resultado = repository.buscarPaginado(nome, editoraId, completa, pageRequest);
        List<ColecaoResponseDTO> items = resultado.items().stream()
                .map(mapper::toResponseDTO)
                .toList();
        return PageResponseDTO.of(items, pageRequest.page(), pageRequest.size(), resultado.totalElements());
    }

    @Override
    public ColecaoResponseDTO findById(Long id) {

        Colecao c = repository.findByIdComAssociacoes(id);
        if (c == null) {
            throw new NotFoundException("Coleção não encontrada.");
        }
        return mapper.toResponseDTO(c);
    }

    @Override
    @Transactional
    public ColecaoResponseDTO create(ColecaoCreateDTO dto) {
        Editora editora = resolveEditora(dto.editoraId());

        Colecao c = new Colecao(
                dto.nome(),
                dto.descricao(),
                dto.dataInicioPublicacao(),
                dto.dataFimPublicacao(),
                editora
        );
        repository.persist(c);
        return mapper.toResponseDTO(c);
    }

    @Override
    @Transactional
    public void update(Long id, ColecaoCreateDTO dto) {
        Colecao c = repository.findById(id);
        if (c == null) {
            throw new NotFoundException("Coleção não encontrada.");
        }
        Editora editora = resolveEditora(dto.editoraId());

        c.atualizar(
                dto.nome(),
                dto.descricao(),
                dto.dataInicioPublicacao(),
                dto.dataFimPublicacao(),
                editora
        );
    }

    @Override
    @Transactional
    public void delete(Long id) {

        if (!repository.deleteById(id)) {
            throw new NotFoundException("Coleção não encontrada.");
        }
    }

    private Editora resolveEditora(Long editoraId) {
        Editora editora = editoraId != null ? editoraRepository.findById(editoraId) : null;
        if (editora == null) {
            throw new NotFoundException("Editora não encontrada.");
        }
        return editora;
    }

}
