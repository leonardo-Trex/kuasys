package br.unitins.service.interfaces;

import br.unitins.dto.common.PageResponseDTO;
import br.unitins.dto.credito.CreditoCreateDTO;
import br.unitins.dto.credito.CreditoResponseDTO;
import br.unitins.model.enums.FuncaoCredito;

public interface CreditoService {

    PageResponseDTO<CreditoResponseDTO> findAll(
            FuncaoCredito funcao,
            Long quadrinhoId,
            Long quadrinistaId,
            int page,
            int size,
            String sort,
            String direction
    );

    CreditoResponseDTO findById(Long id);

    CreditoResponseDTO create(CreditoCreateDTO dto);

    void update(Long id, CreditoCreateDTO dto);

    void delete(Long id);
}
