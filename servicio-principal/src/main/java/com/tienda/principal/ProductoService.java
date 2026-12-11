package com.tienda.principal;

import com.tienda.principal.Dtos.ProductoResponse;
import org.springframework.stereotype.Service;

@Service
public class ProductoService {
    private final DescuentoClient descuentos;

    public ProductoService(DescuentoClient descuentos) { this.descuentos = descuentos; }

    public ProductoResponse toResponse(Producto p) {
        var d = descuentos.consultar(p.getPrecio(), p.getCategoria().getNombre());
        return new ProductoResponse(
                p.getId(), p.getNombre(), p.getPrecio(),
                p.getCategoria().getId(), p.getCategoria().getNombre(),
                d.map(DescuentoClient.Descuento::porcentaje).orElse(null),
                d.map(DescuentoClient.Descuento::precioFinal).orElse(null));
    }
}
