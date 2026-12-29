package br.unitins.mapper;

import br.unitins.dto.usuario.UsuarioCreateDTO;
import br.unitins.dto.usuario.UsuarioResponseDTO;
import br.unitins.model.Usuario;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA_CDI)
public interface UsuarioMapper {

    @Mapping(target = "ativo", ignore = true)
    @Mapping(target = "enderecos", ignore = true)
    Usuario toEntity(UsuarioCreateDTO dto);

    default Usuario toEntity(UsuarioCreateDTO dto, String keycloakId) {
        if (dto == null) {
            return null;
        }
        Usuario usuario = new Usuario(keycloakId);
        usuario.setNome(dto.nome());
        usuario.setEmail(dto.email());
        usuario.setCpf(dto.cpf());
        usuario.setTelefone(dto.telefone());
        return usuario;
    }

    UsuarioResponseDTO toResponseDTO(Usuario usuario);

    List<UsuarioResponseDTO> toResponseDTO(List<Usuario> usuarios);
}
