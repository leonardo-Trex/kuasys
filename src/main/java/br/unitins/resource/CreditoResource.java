package br.unitins.resource;

import br.unitins.dto.common.PageResponseDTO;
import br.unitins.dto.credito.CreditoCreateDTO;
import br.unitins.dto.credito.CreditoResponseDTO;
import br.unitins.model.enums.FuncaoCredito;
import br.unitins.security.Roles;
import br.unitins.service.interfaces.CreditoService;
import jakarta.annotation.security.PermitAll;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;

@Path("/creditos")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CreditoResource {

    @Inject
    CreditoService service;

    @GET
    @PermitAll
    public Response buscarTodos(
            @QueryParam("funcao") FuncaoCredito funcao,
            @QueryParam("quadrinhoId") Long quadrinhoId,
            @QueryParam("quadrinistaId") Long quadrinistaId,
            @QueryParam("page") @DefaultValue("0") int page,
            @QueryParam("size") @DefaultValue("20") int size,
            @QueryParam("sort") String sort,
            @QueryParam("direction") @DefaultValue("asc") String direction
    ) {
        PageResponseDTO<CreditoResponseDTO> pagina = service.findAll(
                funcao, quadrinhoId, quadrinistaId, page, size, sort, direction
        );
        return Response.ok(pagina).build();
    }

    @GET
    @Path("/{id}")
    @PermitAll
    public Response buscarPeloId(@PathParam("id") Long id) {
        return Response.ok(service.findById(id)).build();
    }

    @GET
    @Path("/quadrinho/{quadrinhoId}")
    @PermitAll
    public Response buscarPeloQuadrinho(
            @PathParam("quadrinhoId") Long quadrinhoId,
            @QueryParam("page") @DefaultValue("0") int page,
            @QueryParam("size") @DefaultValue("20") int size,
            @QueryParam("sort") String sort,
            @QueryParam("direction") @DefaultValue("asc") String direction
    ) {
        return Response.ok(service.findAll(null, quadrinhoId, null, page, size, sort, direction)).build();
    }

    @GET
    @Path("/quadrinista/{quadrinistaId}")
    @PermitAll
    public Response buscarPeloQuadrinista(
            @PathParam("quadrinistaId") Long quadrinistaId,
            @QueryParam("page") @DefaultValue("0") int page,
            @QueryParam("size") @DefaultValue("20") int size,
            @QueryParam("sort") String sort,
            @QueryParam("direction") @DefaultValue("asc") String direction
    ) {
        return Response.ok(service.findAll(null, null, quadrinistaId, page, size, sort, direction)).build();
    }

    @GET
    @Path("/funcao/{funcao}")
    @PermitAll
    public Response buscarPelaFuncao(
            @PathParam("funcao") FuncaoCredito funcao,
            @QueryParam("page") @DefaultValue("0") int page,
            @QueryParam("size") @DefaultValue("20") int size,
            @QueryParam("sort") String sort,
            @QueryParam("direction") @DefaultValue("asc") String direction
    ) {
        return Response.ok(service.findAll(funcao, null, null, page, size, sort, direction)).build();
    }

    @POST
    @RolesAllowed(Roles.ADMIN)
    public Response incluir(@Valid CreditoCreateDTO dto) {
        CreditoResponseDTO criado = service.create(dto);
        return Response.status(Status.CREATED).entity(criado).build();
    }

    @PUT
    @Path("/{id}")
    @RolesAllowed(Roles.ADMIN)
    public Response alterar(@PathParam("id") Long id, @Valid CreditoCreateDTO dto) {
        service.update(id, dto);
        return Response.ok().build();
    }

    @DELETE
    @Path("/{id}")
    @RolesAllowed(Roles.ADMIN)
    public Response deletar(@PathParam("id") Long id) {
        service.delete(id);
        return Response.noContent().build();
    }
}
