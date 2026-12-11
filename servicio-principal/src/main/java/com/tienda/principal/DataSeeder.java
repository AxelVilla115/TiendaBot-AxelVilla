package com.tienda.principal;

import java.math.BigDecimal;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/** Carga datos de ejemplo la primera vez (si no hay categorias). */
@Component
public class DataSeeder implements CommandLineRunner {
    private final CategoriaRepository categorias;
    private final ProductoRepository productos;

    public DataSeeder(CategoriaRepository categorias, ProductoRepository productos) {
        this.categorias = categorias; this.productos = productos;
    }

    @Override
    public void run(String... args) {
        if (categorias.count() > 0) return;
        Categoria electronica = categorias.save(new Categoria("Electronica"));
        Categoria ropa = categorias.save(new Categoria("Ropa"));
        Categoria hogar = categorias.save(new Categoria("Hogar"));
        categorias.save(new Categoria("Libros"));
        productos.save(new Producto("Audifonos Bluetooth", new BigDecimal("799.00"), electronica));
        productos.save(new Producto("Teclado mecanico", new BigDecimal("1299.00"), electronica));
        productos.save(new Producto("Playera basica", new BigDecimal("199.90"), ropa));
        productos.save(new Producto("Lampara de escritorio", new BigDecimal("349.00"), hogar));
    }
}
