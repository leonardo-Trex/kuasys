package br.unitins.mapper;

import br.unitins.dto.edicao.EdicaoResponseDTO;
import br.unitins.dto.edicao.EdicaoResumoDTO;
import br.unitins.model.Edicao;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA_CDI,
        uses = {
                EnumMapper.class
        }
)
public interface EdicaoMapper {

    EdicaoResponseDTO toResponseDTO(Edicao edicao);

    List<EdicaoResponseDTO> toResponseDTO(List<Edicao> edicoes);

    EdicaoResumoDTO toResumoDTO(Edicao edicao);

    List<EdicaoResumoDTO> toResumoDTO(List<Edicao> edicao);
}
