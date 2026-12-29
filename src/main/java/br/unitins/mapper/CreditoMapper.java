package br.unitins.mapper;

import br.unitins.dto.credito.CreditoResponseDTO;
import br.unitins.model.Credito;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

import java.util.List;

@Mapper(
        componentModel = MappingConstants.ComponentModel.JAKARTA_CDI,
        uses = {QuadrinhoMapper.class, QuadrinistaMapper.class}
)
public interface CreditoMapper {

    CreditoResponseDTO toResponseDTO(Credito credito);

    List<CreditoResponseDTO> toResponseDTO(List<Credito> creditos);
}
