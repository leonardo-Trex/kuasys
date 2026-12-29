package br.unitins.service.interfaces;

import br.unitins.dto.common.PageResponseDTO;
import br.unitins.dto.usuario.UsuarioCreateDTO;
import br.unitins.dto.usuario.UsuarioResponseDTO;

public interface UsuarioService {

    UsuarioResponseDTO create(UsuarioCreateDTO dto);

    PageResponseDTO<UsuarioResponseDTO> findAll(
            String nome,
            Boolean ativo,
            int page,
            int size,
            String sort,
            String direction
    );

    UsuarioResponseDTO findById(Long id);

    UsuarioResponseDTO findByEmail(String email);

    void delete(Long id);

    UsuarioResponseDTO findAuthenticatedUser();

}
