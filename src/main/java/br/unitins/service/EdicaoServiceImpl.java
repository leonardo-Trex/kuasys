package br.unitins.service;

import br.unitins.dto.common.PageRequest;
import br.unitins.dto.common.PageResponseDTO;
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
import br.unitins.repository.common.PageResult;
import br.unitins.service.interfaces.EdicaoService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@ApplicationScoped
public class EdicaoServiceImpl implements EdicaoService {

    private static final Map<String, String> SORT_FIELDS = Map.of(
            "id", "e.id",
            "nome", "e.nome",
            "preco", "e.preco",
            "estoque", "e.estoque",
            "numero", "e.numero",
            "dataPublicacao", "e.dataPublicacao",
            "dataCadastro", "e.dataCadastro"
    );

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
    public PageResponseDTO<EdicaoResponseDTO> findAll(
            String nome,
            Long editoraId,
            Long colecaoId,
            Long quadrinhoId,
            TipoCapa tipoCapa,
            Boolean disponivel,
            BigDecimal precoMin,
            BigDecimal precoMax,
            int page,
            int size,
            String sort,
            String direction
    ) {
        if (precoMin != null && precoMax != null && precoMin.compareTo(precoMax) > 0) {
            throw new ValidationException("O preço mínimo (precoMin) não pode ser maior que o preço máximo (precoMax).");
        }
        PageRequest pageRequest = PageRequest.of(page, size, sort, direction, SORT_FIELDS, "nome");
        PageResult<Edicao> resultado = edicaoRepository.buscarPaginado(
                nome, editoraId, colecaoId, quadrinhoId, tipoCapa, disponivel, precoMin, precoMax, pageRequest
        );
        List<EdicaoResponseDTO> items = resultado.items().stream()
                .map(mapper::toResponseDTO)
                .toList();
        return PageResponseDTO.of(items, pageRequest.page(), pageRequest.size(), resultado.totalElements());
    }

    @Override
    public EdicaoResponseDTO findById(Long id) {

        Edicao edicao = edicaoRepository.findByIdComAssociacoes(id);
        if (edicao == null) {
            throw new NotFoundException("Edição não encontrada.");
        }
        return mapper.toResponseDTO(edicao);
    }

    @Override
    @Transactional
    public EdicaoResponseDTO create(EdicaoCreateDTO dto) {
        TipoCapa tipoCapa = resolveTipoCapa(dto.tipoCapaId());
        Editora editora = resolveEditora(dto.editoraId());
        Quadrinho quadrinho = resolveQuadrinho(dto.quadrinhoId());
        Colecao colecao = resolveColecaoOpcional(dto.colecaoId());

        Edicao edicao = new Edicao(
                dto.nome(),
                dto.descricao(),
                dto.preco(),
                dto.estoque(),
                dto.numero(),
                dto.dataPublicacao(),
                dto.isbn(),
                dto.tiragem(),
                tipoCapa,
                dto.dimensoes(),
                editora,
                quadrinho,
                colecao
        );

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

        e.atualizar(
                dto.nome(),
                dto.descricao(),
                dto.preco(),
                dto.estoque(),
                dto.numero(),
                dto.dataPublicacao(),
                dto.isbn(),
                dto.tiragem(),
                tipoCapa,
                dto.dimensoes(),
                editora,
                quadrinho,
                colecao
        );
    }

    @Override
    @Transactional
    public void delete(Long id) {

        if (!edicaoRepository.deleteById(id)) {
            throw new NotFoundException("Edição não encontrada.");
        }
    }

    private TipoCapa resolveTipoCapa(Long tipoCapaId) {
        if (tipoCapaId == null) {
            throw new ValidationException("O tipo de capa da edição é obrigatório.");
        }
        return TipoCapa.valueOf(tipoCapaId);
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

}
