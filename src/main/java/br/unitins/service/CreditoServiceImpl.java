package br.unitins.service;

import br.unitins.dto.common.PageRequest;
import br.unitins.dto.common.PageResponseDTO;
import br.unitins.dto.credito.CreditoCreateDTO;
import br.unitins.dto.credito.CreditoResponseDTO;
import br.unitins.exceptions.ConflictException;
import br.unitins.mapper.CreditoMapper;
import br.unitins.model.Credito;
import br.unitins.model.Quadrinho;
import br.unitins.model.Quadrinista;
import br.unitins.model.enums.FuncaoCredito;
import br.unitins.repository.CreditoRepository;
import br.unitins.repository.QuadrinhoRepository;
import br.unitins.repository.QuadrinistaRepository;
import br.unitins.repository.common.PageResult;
import br.unitins.service.interfaces.CreditoService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;

import java.util.Map;
import java.util.Objects;

@ApplicationScoped
public class CreditoServiceImpl implements CreditoService {

    private static final Map<String, String> SORT_FIELDS = Map.of(
            "id", "c.id",
            "funcao", "c.funcao",
            "dataCadastro", "c.dataCadastro"
    );

    @Inject
    CreditoRepository repository;

    @Inject
    QuadrinhoRepository quadrinhoRepository;

    @Inject
    QuadrinistaRepository quadrinistaRepository;

    @Inject
    CreditoMapper mapper;

    @Override
    public PageResponseDTO<CreditoResponseDTO> findAll(
            FuncaoCredito funcao,
            Long quadrinhoId,
            Long quadrinistaId,
            int page,
            int size,
            String sort,
            String direction
    ) {
        PageRequest pageRequest = PageRequest.of(page, size, sort, direction, SORT_FIELDS, "id");
        PageResult<Credito> resultado = repository.buscarPaginado(funcao, quadrinhoId, quadrinistaId, pageRequest);
        return PageResponseDTO.of(
                mapper.toResponseDTO(resultado.items()),
                pageRequest.page(),
                pageRequest.size(),
                resultado.totalElements()
        );
    }

    @Override
    public CreditoResponseDTO findById(Long id) {
        Credito credito = repository.findByIdComAssociacoes(id);
        if (credito == null) {
            throw new NotFoundException("Crédito não encontrado.");
        }
        return mapper.toResponseDTO(credito);
    }

    @Override
    @Transactional
    public CreditoResponseDTO create(CreditoCreateDTO dto) {
        Quadrinho quadrinho = resolveQuadrinho(dto.quadrinhoId());
        Quadrinista quadrinista = resolveQuadrinista(dto.quadrinistaId());

        if (repository.existsDuplicado(dto.quadrinhoId(), dto.quadrinistaId(), dto.funcao())) {
            throw new ConflictException("Este quadrinista já possui crédito com essa função para o quadrinho informado.");
        }

        Credito credito = new Credito(dto.funcao(), quadrinho, quadrinista);
        quadrinho.addCredito(credito);

        repository.persist(credito);
        return mapper.toResponseDTO(credito);
    }

    @Override
    @Transactional
    public void update(Long id, CreditoCreateDTO dto) {
        Credito credito = repository.findById(id);
        if (credito == null) {
            throw new NotFoundException("Crédito não encontrado.");
        }

        Quadrinho quadrinho = resolveQuadrinho(dto.quadrinhoId());
        Quadrinista quadrinista = resolveQuadrinista(dto.quadrinistaId());

        boolean mudouChaveUnica = credito.getFuncao() != dto.funcao()
                || credito.getQuadrinho() == null
                || !Objects.equals(credito.getQuadrinho().getId(), dto.quadrinhoId())
                || credito.getQuadrinista() == null
                || !Objects.equals(credito.getQuadrinista().getId(), dto.quadrinistaId());

        if (mudouChaveUnica && repository.existsDuplicado(dto.quadrinhoId(), dto.quadrinistaId(), dto.funcao())) {
            throw new ConflictException("Este quadrinista já possui crédito com essa função para o quadrinho informado.");
        }

        credito.atualizar(dto.funcao(), quadrinho, quadrinista);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!repository.deleteById(id)) {
            throw new NotFoundException("Crédito não encontrado.");
        }
    }

    private Quadrinho resolveQuadrinho(Long quadrinhoId) {
        Quadrinho quadrinho = quadrinhoId != null ? quadrinhoRepository.findById(quadrinhoId) : null;
        if (quadrinho == null) {
            throw new NotFoundException("Quadrinho não encontrado.");
        }
        return quadrinho;
    }

    private Quadrinista resolveQuadrinista(Long quadrinistaId) {
        Quadrinista quadrinista = quadrinistaId != null ? quadrinistaRepository.findById(quadrinistaId) : null;
        if (quadrinista == null) {
            throw new NotFoundException("Quadrinista não encontrado.");
        }
        return quadrinista;
    }
}
