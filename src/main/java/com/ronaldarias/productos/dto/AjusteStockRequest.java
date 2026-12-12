package com.ronaldarias.productos.dto;

import jakarta.validation.constraints.NotNull;

/** Cantidad positiva para entradas y negativa para salidas. */
public record AjusteStockRequest(@NotNull Integer cantidad) {
}
