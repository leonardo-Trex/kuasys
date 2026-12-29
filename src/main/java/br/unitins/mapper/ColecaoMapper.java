package br.unitins.mapper;

import br.unitins.dto.colecao.ColecaoResponseDTO;
import br.unitins.dto.colecao.ColecaoResumoDTO;
import br.unitins.model.Colecao;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA_CDI,
        uses = {
                EdicaoMapper.class,
                EditoraMapper.class
        })
public interface ColecaoMapper {

    ColecaoResponseDTO toResponseDTO(Colecao colecao);

    List<ColecaoResponseDTO> toResponseDTO(List<Colecao> colecoes);

    ColecaoResumoDTO toResumoDTO(Colecao colecao);

    List<ColecaoResumoDTO> toResumoDTO(List<Colecao> colecoes);
}
