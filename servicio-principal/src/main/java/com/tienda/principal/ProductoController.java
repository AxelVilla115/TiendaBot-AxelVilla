package com.tienda.principal;

import com.tienda.principal.Dtos.*;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/productos")
public class ProductoController {
    private final ProductoRepository productos;
    private final CategoriaRepository categorias;
    private final ProductoService service;

    public ProductoController(ProductoRepository productos, CategoriaRepository categorias, ProductoService service) {
        this.productos = productos; this.categorias = categorias; this.service = service;
    }

    @GetMapping
    @Transactional(readOnly = true)
    public List<ProductoResponse> listar() {
        return productos.findAll().stream().map(service::toResponse).toList();
    }

    @GetMapping("/{id}")
    @Transactional(readOnly = true)
    public ProductoResponse obtener(@PathVariable Long id) {
        Producto p = productos.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto " + id + " no existe"));
        return service.toResponse(p);
    }

    // Protegido con Basic Auth
    @PostMapping
    @Transactional
    public ResponseEntity<ProductoResponse> crear(@Valid @RequestBody ProductoRequest req) {
        Categoria c = categorias.findById(req.categoriaId())
                .orElseThrow(() -> new IllegalArgumentException("La categoria " + req.categoriaId() + " no existe"));
        Producto guardado = productos.save(new Producto(req.nombre().trim(), req.precio(), c));
        return ResponseEntity.status(HttpStatus.CREATED).body(service.toResponse(guardado));
    }
}
