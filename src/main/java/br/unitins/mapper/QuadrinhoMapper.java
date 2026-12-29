package br.unitins.mapper;

import br.unitins.dto.quadrinho.QuadrinhoResponseDTO;
import br.unitins.dto.quadrinho.QuadrinhoResumoDTO;
import br.unitins.model.Quadrinho;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA_CDI)
public interface QuadrinhoMapper {

    QuadrinhoResponseDTO toResponseDTO(Quadrinho quadrinho);

    List<QuadrinhoResponseDTO> toResponseDTO(List<Quadrinho> quadrinho);

    QuadrinhoResumoDTO toResumoDTO(Quadrinho quadrinho);
}
