package br.unitins.mapper;

import br.unitins.dto.endereco.EnderecoResponseDTO;
import br.unitins.model.Endereco;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA_CDI)
public interface EnderecoMapper {

    @Mapping(target = "usuarioId", source = "usuario.id")
    EnderecoResponseDTO toResponseDTO(Endereco endereco);

    List<EnderecoResponseDTO> toResponseDTO(List<Endereco> endereco);
}
