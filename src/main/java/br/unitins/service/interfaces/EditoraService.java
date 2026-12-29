package br.unitins.service.interfaces;

import br.unitins.dto.common.PageResponseDTO;
import br.unitins.dto.editora.EditoraCreateDTO;
import br.unitins.dto.editora.EditoraResponseDTO;

public interface EditoraService {

    PageResponseDTO<EditoraResponseDTO> findAll(
            String nome,
            int page,
            int size,
            String sort,
            String direction
    );

    EditoraResponseDTO findById(Long id);

    EditoraResponseDTO create(EditoraCreateDTO dto);

    void update(Long id, EditoraCreateDTO dto);

    void delete(Long id);
}
