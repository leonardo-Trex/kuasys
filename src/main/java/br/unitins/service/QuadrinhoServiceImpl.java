package br.unitins.service;

import br.unitins.dto.common.PageRequest;
import br.unitins.dto.common.PageResponseDTO;
import br.unitins.dto.quadrinho.QuadrinhoCreateDTO;
import br.unitins.dto.quadrinho.QuadrinhoResponseDTO;
import br.unitins.mapper.QuadrinhoMapper;
import br.unitins.model.Quadrinho;
import br.unitins.model.enums.GeneroQuadrinho;
import br.unitins.repository.QuadrinhoRepository;
import br.unitins.repository.common.PageResult;
import br.unitins.service.interfaces.QuadrinhoService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;

import java.util.List;
import java.util.Map;

@ApplicationScoped
public class QuadrinhoServiceImpl implements QuadrinhoService {

    private static final Map<String, String> SORT_FIELDS = Map.of(
            "id", "q.id",
            "titulo", "q.titulo",
            "genero", "q.genero",
            "dataCadastro", "q.dataCadastro"
    );

    @Inject
    QuadrinhoRepository repository;

    @Inject
    QuadrinhoMapper mapper;

    @Override
    public PageResponseDTO<QuadrinhoResponseDTO> findAll(
            String titulo,
            GeneroQuadrinho genero,
            int page,
            int size,
            String sort,
            String direction
    ) {
        PageRequest pageRequest = PageRequest.of(page, size, sort, direction, SORT_FIELDS, "titulo");
        PageResult<Quadrinho> resultado = repository.buscarPaginado(titulo, genero, pageRequest);
        List<QuadrinhoResponseDTO> items = resultado.items().stream()
                .map(mapper::toResponseDTO)
                .toList();
        return PageResponseDTO.of(items, pageRequest.page(), pageRequest.size(), resultado.totalElements());
    }

    @Override
    public QuadrinhoResponseDTO findById(Long id) {

        Quadrinho q = repository.findById(id);
        if (q == null) {
            throw new NotFoundException("Quadrinho não encontrado.");
        }
        return mapper.toResponseDTO(q);
    }

    @Override
    @Transactional
    public QuadrinhoResponseDTO create(QuadrinhoCreateDTO dto) {

        Quadrinho q = new Quadrinho(dto.titulo(), dto.sinopse(), dto.genero());
        repository.persist(q);
        return mapper.toResponseDTO(q);
    }

    @Override
    @Transactional
    public void update(Long id, QuadrinhoCreateDTO dto) {
        Quadrinho q = repository.findById(id);
        if (q == null) {
            throw new NotFoundException("Quadrinho não encontrado.");
        }

        q.atualizar(dto.titulo(), dto.sinopse(), dto.genero());
    }

    @Override
    @Transactional
    public void delete(Long id) {

        if (!repository.deleteById(id)) {
            throw new NotFoundException("Quadrinho não encontrado.");
        }
    }
}
