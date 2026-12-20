package com.programacion.tesis.dtos;

import com.programacion.tesis.model.Producto;
import lombok.Value;

import java.math.BigDecimal;

@Value
public class ProductoResponse {

    String sku;
    String nombre;
    BigDecimal precio;
    Integer stockDisponible;

    public static ProductoResponse from(Producto producto) {
        return new ProductoResponse(
                producto.getSku(),
                producto.getNombre(),
                producto.getPrecio(),
                producto.getStockDisponible());
    }
}
