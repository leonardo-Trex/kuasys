package br.unitins.service.interfaces;

import br.unitins.dto.credito.CreditoCreateDTO;
import br.unitins.dto.credito.CreditoResponseDTO;
import br.unitins.model.enums.FuncaoCredito;

import java.util.List;

public interface CreditoService {

    List<CreditoResponseDTO> findAll();

    CreditoResponseDTO findById(Long id);

    List<CreditoResponseDTO> findByFuncao(FuncaoCredito funcao);

    List<CreditoResponseDTO> findByQuadrinhoId(Long quadrinhoId);

    List<CreditoResponseDTO> findByQuadrinistaId(Long quadrinistaId);

    CreditoResponseDTO create(CreditoCreateDTO dto);

    void update(Long id, CreditoCreateDTO dto);

    void delete(Long id);
}
