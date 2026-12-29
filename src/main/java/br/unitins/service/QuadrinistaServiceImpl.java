package br.unitins.service;

import br.unitins.dto.quadrinista.QuadrinistaCreateDTO;
import br.unitins.dto.quadrinista.QuadrinistaResponseDTO;
import br.unitins.mapper.QuadrinistaMapper;
import br.unitins.model.Quadrinista;
import br.unitins.repository.QuadrinistaRepository;
import br.unitins.service.interfaces.QuadrinistaService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;

import java.util.List;

@ApplicationScoped
public class QuadrinistaServiceImpl implements QuadrinistaService {

    @Inject
    QuadrinistaRepository repository;

    @Inject
    QuadrinistaMapper mapper;

    @Override
    public List<QuadrinistaResponseDTO> findAll() {

        List<Quadrinista> lista = repository.findAll().list();
        return mapper.toResponseDTO(lista);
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
    public List<QuadrinistaResponseDTO> findByNome(String nome) {

        List<Quadrinista> lista = repository.findByNome(nome).list();
        return mapper.toResponseDTO(lista);
    }

    @Override
    @Transactional
    public QuadrinistaResponseDTO create(QuadrinistaCreateDTO dto) {

        Quadrinista q = mapper.toEntity(dto);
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
        q.setNome(dto.nome());
        q.setNacionalidade(dto.nacionalidade());
        q.setDataNascimento(dto.dataNascimento());
    }

    @Override
    @Transactional
    public void delete(Long id) {

        if (!repository.deleteById(id)) {
            throw new NotFoundException("Quadrinista não encontrado.");
        }
    }

}
