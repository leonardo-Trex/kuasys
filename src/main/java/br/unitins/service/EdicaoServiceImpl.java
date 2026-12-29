package br.unitins.service;

import br.unitins.dto.edicao.EdicaoCreateDTO;
import br.unitins.dto.edicao.EdicaoResponseDTO;
import br.unitins.exceptions.ValidationException;
import br.unitins.mapper.EdicaoMapper;
import br.unitins.model.Colecao;
import br.unitins.model.Edicao;
import br.unitins.model.Editora;
import br.unitins.model.Quadrinho;
import br.unitins.model.enums.TipoCapa;
import br.unitins.repository.ColecaoRepository;
import br.unitins.repository.EdicaoRepository;
import br.unitins.repository.EditoraRepository;
import br.unitins.repository.QuadrinhoRepository;
import br.unitins.service.interfaces.EdicaoService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;

import java.util.List;
import java.util.Objects;

@ApplicationScoped
public class EdicaoServiceImpl implements EdicaoService {

    @Inject
    EdicaoRepository edicaoRepository;

    @Inject
    QuadrinhoRepository quadrinhoRepository;

    @Inject
    EditoraRepository editoraRepository;

    @Inject
    ColecaoRepository colecaoRepository;

    @Inject
    EdicaoMapper mapper;

    @Override
    public List<EdicaoResponseDTO> findAll() {

        return edicaoRepository.findAll().list()
                .stream()
                .map(c -> mapper.toResponseDTO(c))
                .toList();
    }

    @Override
    public EdicaoResponseDTO findById(Long id) {

        Edicao edicao = edicaoRepository.findById(id);
        if (edicao == null) {
            throw new NotFoundException("Edição não encontrada.");
        }
        return mapper.toResponseDTO(edicao);
    }

    @Override
    public List<EdicaoResponseDTO> findByNome(String nome) {

        return edicaoRepository.findByNome(nome).list()
                .stream()
                .map(e -> mapper.toResponseDTO(e))
                .toList();
    }

    @Override
    @Transactional
    public EdicaoResponseDTO create(EdicaoCreateDTO dto) {
        TipoCapa tipoCapa = resolveTipoCapa(dto.tipoCapaId());
        Editora editora = resolveEditora(dto.editoraId());
        Quadrinho quadrinho = resolveQuadrinho(dto.quadrinhoId());
        Colecao colecao = resolveColecaoOpcional(dto.colecaoId());
        validarConsistenciaEditoraColecao(editora, colecao);

        Edicao edicao = mapper.toEntity(dto);
        edicao.setTipoCapa(tipoCapa);
        edicao.setColecao(colecao);
        edicao.setQuadrinho(quadrinho);
        edicao.setEditora(editora);

        edicaoRepository.persist(edicao);
        return mapper.toResponseDTO(edicao);
    }

    @Override
    @Transactional
    public void update(Long id, EdicaoCreateDTO dto) {
        Edicao e = edicaoRepository.findById(id);
        if (e == null) {
            throw new NotFoundException("Edição não encontrada.");
        }

        TipoCapa tipoCapa = resolveTipoCapa(dto.tipoCapaId());
        Editora editora = resolveEditora(dto.editoraId());
        Quadrinho quadrinho = resolveQuadrinho(dto.quadrinhoId());
        Colecao colecao = resolveColecaoOpcional(dto.colecaoId());
        validarConsistenciaEditoraColecao(editora, colecao);

        e.setNome(dto.nome());
        e.setDescricao(dto.descricao());
        e.setPreco(dto.preco());
        e.setNumero(dto.numero());
        e.setDataPublicacao(dto.dataPublicacao());
        e.setIsbn(dto.isbn());
        e.setTiragem(dto.tiragem());
        e.setTipoCapa(tipoCapa);
        e.setDimensoes(dto.dimensoes());
        e.setEstoque(dto.estoque());
        e.setColecao(colecao);
        e.setEditora(editora);
        e.setQuadrinho(quadrinho);
    }

    @Override
    @Transactional
    public void delete(Long id) {

        if (!edicaoRepository.deleteById(id)) {
            throw new NotFoundException("Edição não encontrada.");
        }
    }

    private TipoCapa resolveTipoCapa(Long tipoCapaId) {
        TipoCapa tipoCapa = TipoCapa.valueOf(tipoCapaId);
        if (tipoCapa == null) {
            throw new ValidationException("Tipo de capa inválido: " + tipoCapaId);
        }
        return tipoCapa;
    }

    private Editora resolveEditora(Long editoraId) {
        Editora editora = editoraId != null ? editoraRepository.findById(editoraId) : null;
        if (editora == null) {
            throw new NotFoundException("Editora não encontrada.");
        }
        return editora;
    }

    private Quadrinho resolveQuadrinho(Long quadrinhoId) {
        Quadrinho quadrinho = quadrinhoId != null ? quadrinhoRepository.findById(quadrinhoId) : null;
        if (quadrinho == null) {
            throw new NotFoundException("Quadrinho não encontrado.");
        }
        return quadrinho;
    }

    private Colecao resolveColecaoOpcional(Long colecaoId) {
        if (colecaoId == null) {
            return null;
        }
        Colecao colecao = colecaoRepository.findById(colecaoId);
        if (colecao == null) {
            throw new NotFoundException("Coleção não encontrada.");
        }
        return colecao;
    }

    private void validarConsistenciaEditoraColecao(Editora editora, Colecao colecao) {
        if (colecao == null) {
            return;
        }
        if (colecao.getEditora() == null || !Objects.equals(colecao.getEditora().getId(), editora.getId())) {
            throw new ValidationException("A editora da edição deve ser a mesma editora da coleção informada.");
        }
    }

}
