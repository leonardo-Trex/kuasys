package br.unitins.service;

import br.unitins.dto.colecao.ColecaoCreateDTO;
import br.unitins.dto.colecao.ColecaoResponseDTO;
import br.unitins.exceptions.ValidationException;
import br.unitins.mapper.ColecaoMapper;
import br.unitins.model.Colecao;
import br.unitins.model.Editora;
import br.unitins.repository.ColecaoRepository;
import br.unitins.repository.EditoraRepository;
import br.unitins.service.interfaces.ColecaoService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;

import java.util.List;

@ApplicationScoped
public class ColecaoServiceImpl implements ColecaoService {

    @Inject
    ColecaoRepository repository;

    @Inject
    EditoraRepository editoraRepository;

    @Inject
    ColecaoMapper mapper;

    @Override
    public List<ColecaoResponseDTO> findAll() {

        return repository.findAll().list()
                .stream()
                .map(c -> mapper.toResponseDTO(c))
                .toList();
    }

    @Override
    public ColecaoResponseDTO findById(Long id) {

        Colecao c = repository.findById(id);
        if (c == null) {
            throw new NotFoundException("Coleção não encontrada.");
        }
        return mapper.toResponseDTO(c);
    }

    @Override
    public List<ColecaoResponseDTO> findByNome(String nome) {

        return repository.findByNome(nome).list()
                .stream()
                .map(c -> mapper.toResponseDTO(c))
                .toList();
    }

    @Override
    @Transactional
    public ColecaoResponseDTO create(ColecaoCreateDTO dto) {
        validarPeriodoPublicacao(dto);
        Editora editora = resolveEditora(dto.editoraId());

        Colecao c = mapper.toEntity(dto);
        c.setEditora(editora);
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
        validarPeriodoPublicacao(dto);
        Editora editora = resolveEditora(dto.editoraId());

        c.setNome(dto.nome());
        c.setDescricao(dto.descricao());
        c.setDataInicioPublicacao(dto.dataInicioPublicacao());
        c.setDataFimPublicacao(dto.dataFimPublicacao());
        c.setEditora(editora);
    }

    @Override
    @Transactional
    public void delete(Long id) {

        if (!repository.deleteById(id)) {
            throw new NotFoundException("Coleção não encontrada.");
        }
    }

    private void validarPeriodoPublicacao(ColecaoCreateDTO dto) {
        if (dto.dataFimPublicacao() != null
                && dto.dataInicioPublicacao() != null
                && dto.dataFimPublicacao().isBefore(dto.dataInicioPublicacao())) {
            throw new ValidationException("A data de fim de publicação não pode ser anterior à data de início.");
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
