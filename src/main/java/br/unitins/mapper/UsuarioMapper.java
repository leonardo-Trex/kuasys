package br.unitins.mapper;

import br.unitins.dto.usuario.UsuarioCreateDTO;
import br.unitins.dto.usuario.UsuarioResponseDTO;
import br.unitins.model.Usuario;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA_CDI)
public interface UsuarioMapper {

    default Usuario toEntity(UsuarioCreateDTO dto, String keycloakId) {
        if (dto == null) {
            return null;
        }
        return new Usuario(keycloakId, dto.nome(), dto.email(), dto.cpf(), dto.telefone());
    }

    UsuarioResponseDTO toResponseDTO(Usuario usuario);

    List<UsuarioResponseDTO> toResponseDTO(List<Usuario> usuarios);
}
