package br.unitins.service.interfaces;

import br.unitins.dto.common.PageResponseDTO;
import br.unitins.dto.quadrinho.QuadrinhoCreateDTO;
import br.unitins.dto.quadrinho.QuadrinhoResponseDTO;
import br.unitins.model.enums.GeneroQuadrinho;

public interface QuadrinhoService {

    PageResponseDTO<QuadrinhoResponseDTO> findAll(
            String titulo,
            GeneroQuadrinho genero,
            int page,
            int size,
            String sort,
            String direction
    );

    QuadrinhoResponseDTO findById(Long id);

    QuadrinhoResponseDTO create(QuadrinhoCreateDTO dto);

    void update(Long id, QuadrinhoCreateDTO dto);

    void delete(Long id);
}
