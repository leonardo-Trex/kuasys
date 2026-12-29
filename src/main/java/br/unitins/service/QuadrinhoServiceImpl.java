package br.unitins.service;

import br.unitins.dto.quadrinho.QuadrinhoCreateDTO;
import br.unitins.dto.quadrinho.QuadrinhoResponseDTO;
import br.unitins.mapper.QuadrinhoMapper;
import br.unitins.model.Quadrinho;
import br.unitins.repository.QuadrinhoRepository;
import br.unitins.service.interfaces.QuadrinhoService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;

import java.util.List;

@ApplicationScoped
public class QuadrinhoServiceImpl implements QuadrinhoService {

    @Inject
    QuadrinhoRepository repository;

    @Inject
    QuadrinhoMapper mapper;

    @Override
    public List<QuadrinhoResponseDTO> findAll() {

        return repository.findAll().list()
                .stream()
                .map(c -> mapper.toResponseDTO(c))
                .toList();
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
    public List<QuadrinhoResponseDTO> findByTitulo(String titulo) {

        return repository.findByTitulo(titulo).list()
                .stream()
                .map(c -> mapper.toResponseDTO(c))
                .toList();
    }

    @Override
    @Transactional
    public QuadrinhoResponseDTO create(QuadrinhoCreateDTO dto) {

        Quadrinho q = mapper.toEntity(dto);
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

        q.setTitulo(dto.titulo());
        q.setSinopse(dto.sinopse());
        q.setGenero(dto.genero());
    }

    @Override
    @Transactional
    public void delete(Long id) {

        if (!repository.deleteById(id)) {
            throw new NotFoundException("Quadrinho não encontrado.");
        }
    }
}
