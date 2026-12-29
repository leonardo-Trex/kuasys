package br.unitins.service;

import br.unitins.dto.common.PageRequest;
import br.unitins.dto.common.PageResponseDTO;
import br.unitins.dto.quadrinista.QuadrinistaCreateDTO;
import br.unitins.dto.quadrinista.QuadrinistaResponseDTO;
import br.unitins.mapper.QuadrinistaMapper;
import br.unitins.model.Quadrinista;
import br.unitins.repository.QuadrinistaRepository;
import br.unitins.repository.common.PageResult;
import br.unitins.service.interfaces.QuadrinistaService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;

import java.util.Map;

@ApplicationScoped
public class QuadrinistaServiceImpl implements QuadrinistaService {

    private static final Map<String, String> SORT_FIELDS = Map.of(
            "id", "q.id",
            "nome", "q.nome",
            "nacionalidade", "q.nacionalidade",
            "dataNascimento", "q.dataNascimento",
            "dataCadastro", "q.dataCadastro"
    );

    @Inject
    QuadrinistaRepository repository;

    @Inject
    QuadrinistaMapper mapper;

    @Override
    public PageResponseDTO<QuadrinistaResponseDTO> findAll(
            String nome,
            String nacionalidade,
            int page,
            int size,
            String sort,
            String direction
    ) {
        PageRequest pageRequest = PageRequest.of(page, size, sort, direction, SORT_FIELDS, "nome");
        PageResult<Quadrinista> resultado = repository.buscarPaginado(nome, nacionalidade, pageRequest);
        return PageResponseDTO.of(
                mapper.toResponseDTO(resultado.items()),
                pageRequest.page(),
                pageRequest.size(),
                resultado.totalElements()
        );
    }

    @Override
    public QuadrinistaResponseDTO findById(Long id) {

        Quadrinista q = repository.findById(id);
        if (q == null) {
            throw new NotFoundException("Quadrinista não encontrado.");
        }
        return mapper.toResponseDTO(q);
    }

    @Override
    @Transactional
    public QuadrinistaResponseDTO create(QuadrinistaCreateDTO dto) {

        Quadrinista q = new Quadrinista(dto.nome(), dto.nacionalidade(), dto.dataNascimento());
        repository.persist(q);
        return mapper.toResponseDTO(q);
    }

    @Override
    @Transactional
    public void update(Long id, QuadrinistaCreateDTO dto) {
        Quadrinista q = repository.findById(id);
        if (q == null) {
            throw new NotFoundException("Quadrinista não encontrado.");
        }
        q.atualizar(dto.nome(), dto.nacionalidade(), dto.dataNascimento());
    }

    @Override
    @Transactional
    public void delete(Long id) {

        if (!repository.deleteById(id)) {
            throw new NotFoundException("Quadrinista não encontrado.");
        }
    }

}
