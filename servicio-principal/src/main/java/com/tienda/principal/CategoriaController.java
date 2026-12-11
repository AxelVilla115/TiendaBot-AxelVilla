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
@RequestMapping("/categorias")
public class CategoriaController {
    private final CategoriaRepository categorias;
    private final ProductoRepository productos;
    private final ProductoService service;

    public CategoriaController(CategoriaRepository categorias, ProductoRepository productos, ProductoService service) {
        this.categorias = categorias; this.productos = productos; this.service = service;
    }

    // La vista de la relacion: categorias con sus productos
    @GetMapping
    @Transactional(readOnly = true)
    public List<CategoriaResponse> listar() {
        return categorias.findAll().stream()
                .map(c -> new CategoriaResponse(c.getId(), c.getNombre(),
                        c.getProductos().stream().map(service::toResponse).toList()))
                .toList();
    }

    @GetMapping("/{id}/productos")
    @Transactional(readOnly = true)
    public List<ProductoResponse> productosDeCategoria(@PathVariable Long id) {
        if (!categorias.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Categoria " + id + " no existe");
        }
        return productos.findByCategoriaId(id).stream().map(service::toResponse).toList();
    }

    // Protegido con Basic Auth
    @PostMapping
    public ResponseEntity<CategoriaResponse> crear(@Valid @RequestBody CategoriaRequest req) {
        Categoria c = categorias.save(new Categoria(req.nombre().trim()));
        return ResponseEntity.status(HttpStatus.CREATED).body(new CategoriaResponse(c.getId(), c.getNombre(), List.of()));
    }
}
