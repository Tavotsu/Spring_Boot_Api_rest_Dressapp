package com.dressapp.sprgapi.restapi.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.dressapp.sprgapi.restapi.model.Product;
import com.dressapp.sprgapi.restapi.repository.ProductRepository;

// Swagger/OpenAPI
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.*;
import io.swagger.v3.oas.annotations.media.*;

@RestController
@RequestMapping("/api/v1")
@Tag(name = "Productos", description = "Operaciones CRUD para productos")
public class ProductController {

    @Autowired
    private ProductRepository productRepository;

    // ─────────────────────────────────────────────────────────────
    // POST: Crear nuevo producto
    // ─────────────────────────────────────────────────────────────
    @PostMapping("product")
    @Operation(summary = "Crear producto", description = "Registra un nuevo producto")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Producto creado",
            content = @Content(schema = @Schema(implementation = Product.class))),
        @ApiResponse(responseCode = "400", description = "Datos inválidos")
    })
    public ResponseEntity<Product> insertProduct(
            @Parameter(description = "Datos del nuevo producto", required = true)
            @RequestBody Product producto) {

        Product savedProduct = productRepository.save(producto);
        return new ResponseEntity<>(savedProduct, HttpStatus.CREATED);
    }

    // ─────────────────────────────────────────────────────────────
    // GET: Listar todos los productos
    // ─────────────────────────────────────────────────────────────
    @GetMapping("products")
    @Operation(summary = "Listar productos", description = "Obtiene todos los productos registrados")
    @ApiResponse(responseCode = "200", description = "Lista de productos",
        content = @Content(array = @ArraySchema(schema = @Schema(implementation = Product.class))))
    public ResponseEntity<List<Product>> getAllProducts() {
        List<Product> products = productRepository.findAll();
        return new ResponseEntity<>(products, HttpStatus.OK);
    }

    // ─────────────────────────────────────────────────────────────
    // GET: Obtener producto por ID
    // ─────────────────────────────────────────────────────────────
    @GetMapping("product/{id}")
    @Operation(summary = "Buscar producto por ID", description = "Devuelve un producto según su ID")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Producto encontrado",
            content = @Content(schema = @Schema(implementation = Product.class))),
        @ApiResponse(responseCode = "404", description = "Producto no encontrado")
    })
    public ResponseEntity<Product> getProductById(
            @Parameter(description = "ID del producto", required = true)
            @PathVariable("id") int id) {

        return productRepository.findById(id)
                .map(product -> new ResponseEntity<>(product, HttpStatus.OK))
                .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    // ─────────────────────────────────────────────────────────────
    // GET: Filtrar productos por categoría
    // ─────────────────────────────────────────────────────────────
    @GetMapping("products/categoria/{categoria}")
    @Operation(summary = "Filtrar productos por categoría", description = "Devuelve productos de una categoría específica")
    @ApiResponse(responseCode = "200", description = "Productos encontrados",
        content = @Content(array = @ArraySchema(schema = @Schema(implementation = Product.class))))
    public ResponseEntity<List<Product>> getProductsByCategoria(
            @Parameter(description = "Nombre de la categoría", required = true)
            @PathVariable String categoria) {

        List<Product> products = productRepository.findByCategoria(categoria);
        return new ResponseEntity<>(products, HttpStatus.OK);
    }

    // ─────────────────────────────────────────────────────────────
    // PUT: Actualizar producto
    // ─────────────────────────────────────────────────────────────
    @PutMapping("product/{id}")
    @Operation(summary = "Actualizar producto", description = "Modifica los datos de un producto existente")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Producto actualizado",
            content = @Content(schema = @Schema(implementation = Product.class))),
        @ApiResponse(responseCode = "404", description = "Producto no encontrado")
    })
    public ResponseEntity<Product> updateProduct(
            @Parameter(description = "ID del producto a actualizar", required = true)
            @PathVariable("id") int id,

            @Parameter(description = "Nuevos datos del producto", required = true)
            @RequestBody Product productoActualizado) {

        return productRepository.findById(id)
                .map(productoExistente -> {
                    productoExistente.setNombre(productoActualizado.getNombre());
                    productoExistente.setCategoria(productoActualizado.getCategoria());
                    productoExistente.setPrecio(productoActualizado.getPrecio());
                    productoExistente.setDescripcion(productoActualizado.getDescripcion());
                    Product updated = productRepository.save(productoExistente);
                    return new ResponseEntity<>(updated, HttpStatus.OK);
                })
                .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    // ─────────────────────────────────────────────────────────────
    // DELETE: Eliminar producto
    // ─────────────────────────────────────────────────────────────
    @DeleteMapping("product/{id}")
    @Operation(summary = "Eliminar producto", description = "Borra un producto si existe")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Producto eliminado"),
        @ApiResponse(responseCode = "404", description = "Producto no encontrado")
    })
    public ResponseEntity<Void> deleteProduct(
            @Parameter(description = "ID del producto a eliminar", required = true)
            @PathVariable("id") int id) {

        return productRepository.findById(id)
                .map(producto -> {
                    productRepository.delete(producto);
                    return new ResponseEntity<Void>(HttpStatus.NO_CONTENT);
                })
                .orElse(new ResponseEntity<Void>(HttpStatus.NOT_FOUND));
    }
}

