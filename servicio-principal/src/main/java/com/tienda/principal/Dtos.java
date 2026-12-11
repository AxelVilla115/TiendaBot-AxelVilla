package com.tienda.principal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.util.List;

public class Dtos {
    public record ProductoRequest(
            @NotBlank(message = "nombre es obligatorio") String nombre,
            @NotNull(message = "precio es obligatorio") @Positive(message = "precio debe ser mayor a 0") BigDecimal precio,
            @NotNull(message = "categoriaId es obligatorio") Long categoriaId) {}

    public record CategoriaRequest(@NotBlank(message = "nombre es obligatorio") String nombre) {}

    // descuentoPorcentaje y precioFinal van null si el auxiliar no responde
    public record ProductoResponse(Long id, String nombre, BigDecimal precio,
                                   Long categoriaId, String categoria,
                                   BigDecimal descuentoPorcentaje, BigDecimal precioFinal) {}

    public record CategoriaResponse(Long id, String nombre, List<ProductoResponse> productos) {}
}
