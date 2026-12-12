package com.ronaldarias.productos.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record ProductoRequest(
        @NotBlank @Pattern(regexp = "^[A-Z]{3}-\\d{3}$", message = "debe tener el formato ABC-123") String sku,
        @NotBlank @Size(min = 3, max = 120) String nombre,
        @NotBlank @Size(max = 60) String categoria,
        @NotNull @DecimalMin(value = "0.01") BigDecimal precio,
        @Min(0) int stock) {
}
