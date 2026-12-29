package br.unitins.resource;

import br.unitins.dto.quadrinista.QuadrinistaCreateDTO;
import br.unitins.dto.quadrinista.QuadrinistaResponseDTO;
import br.unitins.security.Roles;
import br.unitins.service.interfaces.QuadrinistaService;
import jakarta.annotation.security.PermitAll;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;

import java.util.List;

@Path("/quadrinistas")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class QuadrinistaResource {

    @Inject
    QuadrinistaService service;

    @GET
    @PermitAll
    public Response buscarTodo() {

        List<QuadrinistaResponseDTO> lista = service.findAll();
        return Response
                .ok(lista)
                .build();
    }

    @GET
    @Path("/{id}")
    @PermitAll
    public Response buscarPeloId(@PathParam("id") Long id) {

        return Response
                .ok(service.findById(id))
                .build();
    }

    @DELETE
    @Path("/{id}")
    @RolesAllowed(Roles.ADMIN)
    public Response deletar(@PathParam("id") Long id) {

        service.delete(id);
        return Response
                .noContent()
                .build();
    }

    @POST
    @RolesAllowed(Roles.ADMIN)
    public Response incluir(QuadrinistaCreateDTO dto) {

        QuadrinistaResponseDTO response = service.create(dto);
        return Response
                .status(Status.CREATED)
                .entity(response)
                .build();
    }

    @PUT
    @Path("/{id}")
    @RolesAllowed(Roles.ADMIN)
    public Response alterar(@PathParam("id") Long id, QuadrinistaCreateDTO dto) {
//        TODO: Consertar esse cara quando o UpdateDTO existir
//        service.update(id, QuadrinistaMapper.toEntity(dto));

        return Response
                .ok()
                .build();
    }
}
