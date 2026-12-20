package com.programacion.tesis.controller;

import com.programacion.tesis.dtos.DescuentoRequest;
import com.programacion.tesis.dtos.ProductoResponse;
import com.programacion.tesis.model.Producto;
import com.programacion.tesis.model.StockInsuficienteException;
import com.programacion.tesis.service.InventarioService;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import lombok.RequiredArgsConstructor;

import java.util.Map;
import java.util.NoSuchElementException;

@Path("/api/inventario")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@RequiredArgsConstructor
public class InventarioResource {
    private final InventarioService service;

    @GET
    @Path("/{sku}")
    public Response consultarStock(@PathParam("sku") String sku) {
        return service.consultarStock(sku)
                .map(p -> Response.ok(ProductoResponse.from(p)).build())
                .orElseGet(() -> error(Response.Status.NOT_FOUND, "Producto no encontrado: " + sku));
    }

    @POST
    @Path("/{sku}/descuentos")
    public Response descontarStock(@PathParam("sku") String sku, DescuentoRequest request) {
        try {
            Producto actualizado = service.descontarStock(sku, request.getCantidad());
            return Response.ok(ProductoResponse.from(actualizado)).build();
        } catch (NoSuchElementException e) {
            return error(Response.Status.NOT_FOUND, e.getMessage());
        } catch (StockInsuficienteException e) {
            return error(Response.Status.CONFLICT, e.getMessage());
        } catch (IllegalArgumentException e) {
            return error(Response.Status.BAD_REQUEST, e.getMessage());
        }
    }

    private Response error(Response.Status status, String mensaje) {
        return Response.status(status).entity(Map.of("error", mensaje)).build();
    }
}
