package br.unitins.service.interfaces;

import br.unitins.dto.colecao.ColecaoCreateDTO;
import br.unitins.dto.colecao.ColecaoResponseDTO;
import br.unitins.dto.common.PageResponseDTO;

public interface ColecaoService {

    PageResponseDTO<ColecaoResponseDTO> findAll(
            String nome,
            Long editoraId,
            Boolean completa,
            int page,
            int size,
            String sort,
            String direction
    );

    ColecaoResponseDTO findById(Long id);

    ColecaoResponseDTO create(ColecaoCreateDTO dto);

    void update(Long id, ColecaoCreateDTO dto);

    void delete(Long id);

}
