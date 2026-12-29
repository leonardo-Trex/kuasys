package br.unitins.resource;

import br.unitins.dto.common.PageResponseDTO;
import br.unitins.dto.quadrinho.QuadrinhoCreateDTO;
import br.unitins.dto.quadrinho.QuadrinhoResponseDTO;
import br.unitins.model.enums.GeneroQuadrinho;
import br.unitins.security.Roles;
import br.unitins.service.interfaces.QuadrinhoService;
import jakarta.annotation.security.PermitAll;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;

@Path("/quadrinhos")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class QuadrinhoResource {

    @Inject
    QuadrinhoService service;

    @GET
    @PermitAll
    public Response buscarTodos(
            @QueryParam("titulo") String titulo,
            @QueryParam("genero") GeneroQuadrinho genero,
            @QueryParam("page") @DefaultValue("0") int page,
            @QueryParam("size") @DefaultValue("20") int size,
            @QueryParam("sort") String sort,
            @QueryParam("direction") @DefaultValue("asc") String direction
    ) {
        PageResponseDTO<QuadrinhoResponseDTO> pagina = service.findAll(
                titulo, genero, page, size, sort, direction
        );
        return Response.ok(pagina).build();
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
    public Response incluir(@Valid QuadrinhoCreateDTO dto) {

        QuadrinhoResponseDTO q = service.create(dto);

        return Response
                .status(Status.CREATED)
                .entity(q)
                .build();
    }

    @PUT
    @Path("/{id}")
    @RolesAllowed(Roles.ADMIN)
    public Response alterar(@PathParam("id") Long id, @Valid QuadrinhoCreateDTO dto) {
        service.update(id, dto);

        return Response
                .ok()
                .build();
    }
}
