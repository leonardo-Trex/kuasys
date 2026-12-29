package br.unitins.service.interfaces;

import br.unitins.dto.common.PageResponseDTO;
import br.unitins.dto.quadrinista.QuadrinistaCreateDTO;
import br.unitins.dto.quadrinista.QuadrinistaResponseDTO;

public interface QuadrinistaService {

    PageResponseDTO<QuadrinistaResponseDTO> findAll(
            String nome,
            String nacionalidade,
            int page,
            int size,
            String sort,
            String direction
    );

    QuadrinistaResponseDTO findById(Long id);

    QuadrinistaResponseDTO create(QuadrinistaCreateDTO dto);

    void update(Long id, QuadrinistaCreateDTO dto);

    void delete(Long id);
}
