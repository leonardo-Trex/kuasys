package br.unitins.resource;

import br.unitins.dto.common.PageResponseDTO;
import br.unitins.dto.pedido.PedidoCreateDTO;
import br.unitins.dto.pedido.PedidoResponseDTO;
import br.unitins.dto.pedido.PedidoStatusUpdateDTO;
import br.unitins.model.enums.StatusPedido;
import br.unitins.security.Roles;
import br.unitins.service.interfaces.PedidoService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/pedidos")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class PedidoResource {

    @Inject
    PedidoService pedidoService;

    @GET
    @RolesAllowed(Roles.ADMIN)
    public Response buscarTodos(
            @QueryParam("status") StatusPedido status,
            @QueryParam("usuarioId") Long usuarioId,
            @QueryParam("page") @DefaultValue("0") int page,
            @QueryParam("size") @DefaultValue("20") int size,
            @QueryParam("sort") String sort,
            @QueryParam("direction") @DefaultValue("desc") String direction
    ) {
        PageResponseDTO<PedidoResponseDTO> pedidos = pedidoService.findAll(
                status, usuarioId, page, size, sort, direction
        );
        return Response.ok(pedidos).build();
    }

    @GET
    @Path("/me")
    @RolesAllowed({Roles.USER, Roles.ADMIN})
    public Response buscarMeusPedidos(
            @QueryParam("status") StatusPedido status,
            @QueryParam("page") @DefaultValue("0") int page,
            @QueryParam("size") @DefaultValue("20") int size,
            @QueryParam("sort") String sort,
            @QueryParam("direction") @DefaultValue("desc") String direction
    ) {
        PageResponseDTO<PedidoResponseDTO> pedidos = pedidoService.findByUsuario(
                status, page, size, sort, direction
        );
        return Response.ok(pedidos).build();
    }

    @GET
    @Path("/{id}")
    @RolesAllowed({Roles.USER, Roles.ADMIN})
    public Response buscarPeloId(@PathParam("id") Long id) {
        PedidoResponseDTO pedido = pedidoService.findById(id);
        return Response.ok(pedido).build();
    }

    @POST
    @RolesAllowed({Roles.USER, Roles.ADMIN})
    public Response criarPedido(@Valid PedidoCreateDTO dto) {

        PedidoResponseDTO responseDTO = pedidoService.createPedido(dto);

        return Response
                .status(Response.Status.CREATED)
                .entity(responseDTO)
                .build();
    }

    @PATCH
    @Path("/{id}/status")
    @RolesAllowed(Roles.ADMIN)
    public Response atualizarStatus(@PathParam("id") Long id, @Valid PedidoStatusUpdateDTO dto) {
        PedidoResponseDTO responseDTO = pedidoService.atualizarStatus(id, dto.status());
        return Response.ok(responseDTO).build();
    }

    @PATCH
    @Path("/{id}/cancelar")
    @RolesAllowed({Roles.USER, Roles.ADMIN})
    public Response cancelarPedido(@PathParam("id") Long id) {
        PedidoResponseDTO responseDTO = pedidoService.cancelarPedido(id);
        return Response.ok(responseDTO).build();
    }
}
