package br.unitins.resource;

import br.unitins.dto.carrinho.CarrinhoCheckoutDTO;
import br.unitins.dto.carrinho.CarrinhoItemRequestDTO;
import br.unitins.dto.carrinho.CarrinhoItemUpdateDTO;
import br.unitins.dto.carrinho.CarrinhoResponseDTO;
import br.unitins.dto.pedido.PedidoResponseDTO;
import br.unitins.security.Roles;
import br.unitins.service.interfaces.CarrinhoService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/carrinho")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CarrinhoResource {

    @Inject
    CarrinhoService service;

    @GET
    @RolesAllowed({Roles.USER, Roles.ADMIN})
    public Response buscarCarrinho() {
        CarrinhoResponseDTO carrinho = service.buscarCarrinho();
        return Response.ok(carrinho).build();
    }

    @POST
    @Path("/itens")
    @RolesAllowed({Roles.USER, Roles.ADMIN})
    public Response adicionarItem(@Valid CarrinhoItemRequestDTO dto) {
        CarrinhoResponseDTO carrinho = service.adicionarItem(dto);
        return Response.ok(carrinho).build();
    }

    @PUT
    @Path("/itens/{edicaoId}")
    @RolesAllowed({Roles.USER, Roles.ADMIN})
    public Response atualizarQuantidade(@PathParam("edicaoId") Long edicaoId, @Valid CarrinhoItemUpdateDTO dto) {
        CarrinhoResponseDTO carrinho = service.atualizarQuantidade(edicaoId, dto);
        return Response.ok(carrinho).build();
    }

    @DELETE
    @Path("/itens/{edicaoId}")
    @RolesAllowed({Roles.USER, Roles.ADMIN})
    public Response removerItem(@PathParam("edicaoId") Long edicaoId) {
        service.removerItem(edicaoId);
        return Response.noContent().build();
    }

    @DELETE
    @RolesAllowed({Roles.USER, Roles.ADMIN})
    public Response limparCarrinho() {
        service.limparCarrinho();
        return Response.noContent().build();
    }

    @POST
    @Path("/checkout")
    @RolesAllowed({Roles.USER, Roles.ADMIN})
    public Response finalizarCheckout(@Valid CarrinhoCheckoutDTO dto) {
        PedidoResponseDTO pedido = service.finalizarCheckout(dto);
        return Response.status(Response.Status.CREATED).entity(pedido).build();
    }
}
