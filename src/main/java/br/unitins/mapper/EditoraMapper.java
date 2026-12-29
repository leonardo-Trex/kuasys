package br.unitins.mapper;

import br.unitins.dto.editora.EditoraResponseDTO;
import br.unitins.model.Editora;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA_CDI)
public interface EditoraMapper {

    EditoraResponseDTO toResponseDTO(Editora editora);

    List<EditoraResponseDTO> toResponseDTO(List<Editora> editoras);
}
