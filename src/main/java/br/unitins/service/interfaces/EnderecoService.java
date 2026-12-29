package br.unitins.service.interfaces;

import br.unitins.dto.common.PageResponseDTO;
import br.unitins.dto.endereco.EnderecoCreateDTO;
import br.unitins.dto.endereco.EnderecoResponseDTO;

public interface EnderecoService {

    PageResponseDTO<EnderecoResponseDTO> findAll(
            Long usuarioId,
            String cidade,
            String estado,
            int page,
            int size,
            String sort,
            String direction
    );

    EnderecoResponseDTO findById(Long id);

    PageResponseDTO<EnderecoResponseDTO> findByUsuarioId(
            Long id,
            int page,
            int size,
            String sort,
            String direction
    );

    PageResponseDTO<EnderecoResponseDTO> findByUsuarioAutenticado(
            int page,
            int size,
            String sort,
            String direction
    );

    EnderecoResponseDTO create(EnderecoCreateDTO dto);

    void update(Long id, EnderecoCreateDTO dto);

    void definirPrincipal(Long id);

    void delete(Long id);
}
