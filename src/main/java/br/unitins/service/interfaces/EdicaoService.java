package br.unitins.service.interfaces;

import br.unitins.dto.common.PageResponseDTO;
import br.unitins.dto.edicao.EdicaoCreateDTO;
import br.unitins.dto.edicao.EdicaoResponseDTO;
import br.unitins.model.enums.TipoCapa;

import java.math.BigDecimal;

public interface EdicaoService {

    PageResponseDTO<EdicaoResponseDTO> findAll(
            String nome,
            Long editoraId,
            Long colecaoId,
            Long quadrinhoId,
            TipoCapa tipoCapa,
            Boolean disponivel,
            BigDecimal precoMin,
            BigDecimal precoMax,
            int page,
            int size,
            String sort,
            String direction
    );

    EdicaoResponseDTO findById(Long id);

    EdicaoResponseDTO create(EdicaoCreateDTO dto);

    void update(Long id, EdicaoCreateDTO dto);

    void delete(Long id);

}
