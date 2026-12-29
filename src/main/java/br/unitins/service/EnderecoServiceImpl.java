package br.unitins.service;

import br.unitins.dto.endereco.EnderecoCreateDTO;
import br.unitins.dto.endereco.EnderecoResponseDTO;
import br.unitins.mapper.EnderecoMapper;
import br.unitins.model.Endereco;
import br.unitins.model.Usuario;
import br.unitins.repository.EnderecoRepository;
import br.unitins.security.CurrentUserService;
import br.unitins.service.interfaces.EnderecoService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;

import java.util.List;

@ApplicationScoped
public class EnderecoServiceImpl implements EnderecoService {

    @Inject
    EnderecoRepository repository;

    @Inject
    EnderecoMapper mapper;

    @Inject
    CurrentUserService currentUserService;

    @Override
    public List<EnderecoResponseDTO> findAll() {

        List<Endereco> lista = repository.findAll().list();
        return mapper.toResponseDTO(lista);
    }

    @Override
    public EnderecoResponseDTO findById(Long id) {

        Endereco e = repository.findById(id);
        if (e == null) {
            throw new NotFoundException("Endereço não encontrado.");
        }
        currentUserService.assertOwnerOrAdmin(e.getUsuario());
        return mapper.toResponseDTO(e);
    }

    @Override
    public List<EnderecoResponseDTO> findByUsuarioId(Long id) {

        currentUserService.assertOwnerOrAdminByUsuarioId(id);
        List<Endereco> lista = repository.findByUsuarioId(id);
        return mapper.toResponseDTO(lista);
    }

    @Override
    public List<EnderecoResponseDTO> findByUsuarioAutenticado() {

        Usuario usuario = currentUserService.getUsuarioAutenticado();
        List<Endereco> lista = repository.findByUsuarioId(usuario.getId());
        return mapper.toResponseDTO(lista);
    }

    @Override
    @Transactional
    public EnderecoResponseDTO create(EnderecoCreateDTO dto) {

        Usuario usuario = currentUserService.getUsuarioAutenticado();
        Endereco e = mapper.toEntity(dto);
        e.setPrincipal(repository.findByUsuarioId(usuario.getId()).isEmpty());
        usuario.addEndereco(e);
        repository.persist(e);
        return mapper.toResponseDTO(e);
    }

    @Override
    @Transactional
    public void update(Long id, EnderecoCreateDTO dto) {
        Endereco e = repository.findById(id);
        if (e == null) {
            throw new NotFoundException("Endereço não encontrado.");
        }
        currentUserService.assertOwnerOrAdmin(e.getUsuario());

        e.setLogradouro(dto.logradouro());
        e.setNumero(dto.numero());
        e.setComplemento(dto.complemento());
        e.setBairro(dto.bairro());
        e.setCidade(dto.cidade());
        e.setEstado(dto.estado());
        e.setCep(dto.cep());
    }

    @Override
    @Transactional
    public void definirPrincipal(Long id) {
        Endereco alvo = repository.findById(id);
        if (alvo == null) {
            throw new NotFoundException("Endereço não encontrado.");
        }
        currentUserService.assertOwnerOrAdmin(alvo.getUsuario());

        List<Endereco> enderecosDoUsuario = repository.findByUsuarioId(alvo.getUsuario().getId());
        for (Endereco endereco : enderecosDoUsuario) {
            endereco.setPrincipal(false);
        }
        alvo.setPrincipal(true);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Endereco alvo = repository.findById(id);
        if (alvo == null) {
            throw new NotFoundException("Endereço não encontrado.");
        }
        currentUserService.assertOwnerOrAdmin(alvo.getUsuario());

        boolean eraPrincipal = Boolean.TRUE.equals(alvo.getPrincipal());
        Usuario proprietario = alvo.getUsuario();
        Long usuarioId = proprietario.getId();

        proprietario.removeEndereco(alvo);
        repository.delete(alvo);

        if (eraPrincipal) {
            List<Endereco> restantes = repository.findByUsuarioId(usuarioId);
            for (Endereco candidato : restantes) {
                if (candidato != alvo && !candidato.equals(alvo)) {
                    candidato.setPrincipal(true);
                    break;
                }
            }
        }
    }

}
