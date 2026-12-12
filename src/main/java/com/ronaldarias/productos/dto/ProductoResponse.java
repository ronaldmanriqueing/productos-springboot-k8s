package com.ronaldarias.productos.dto;

import com.ronaldarias.productos.model.Producto;

import java.math.BigDecimal;
import java.time.Instant;

public record ProductoResponse(Long id, String sku, String nombre, String categoria,
                               BigDecimal precio, int stock, Instant actualizadoEn) {

    public static ProductoResponse de(Producto p) {
        return new ProductoResponse(p.getId(), p.getSku(), p.getNombre(), p.getCategoria(),
                p.getPrecio(), p.getStock(), p.getActualizadoEn());
    }
}
