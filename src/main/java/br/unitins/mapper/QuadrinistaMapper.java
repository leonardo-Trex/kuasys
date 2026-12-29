package br.unitins.mapper;

import br.unitins.dto.quadrinista.QuadrinistaResponseDTO;
import br.unitins.model.Quadrinista;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA_CDI)
public interface QuadrinistaMapper {

    QuadrinistaResponseDTO toResponseDTO(Quadrinista quadrinista);

    List<QuadrinistaResponseDTO> toResponseDTO(List<Quadrinista> lista);
}
