package com.dressapp.sprgapi.restapi.controller;


//Hecho por Matias Caileo

import java.util.List;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.dressapp.sprgapi.restapi.assembler.PedidoModelAssembler;
import com.dressapp.sprgapi.restapi.dto.PedidoDTO;
import com.dressapp.sprgapi.restapi.model.Category;
import com.dressapp.sprgapi.restapi.model.Pedido;
import com.dressapp.sprgapi.restapi.model.PedidoProducto;
import com.dressapp.sprgapi.restapi.model.Product;
import com.dressapp.sprgapi.restapi.repository.CategoryRepository;
import com.dressapp.sprgapi.restapi.repository.PedidoRepository;
import com.dressapp.sprgapi.restapi.repository.ProductRepository;
import com.dressapp.sprgapi.restapi.repository.UserRepository;

import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.CollectionModel;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/v1")
@Tag(name = "Pedidos", description = "Operaciones CRUD para pedidos y sus ítems")
public class PedidoController {

    @Autowired 
    private PedidoRepository pedidoRepository;

    @Autowired 
    private CategoryRepository categoryRepository;

    @Autowired 
    private UserRepository userRepository;

    @Autowired 
    private ProductRepository productRepository;

    @Autowired
    private PedidoModelAssembler pedidoAssembler;

    @GetMapping("/pedido/{id}")
    public ResponseEntity<EntityModel<Pedido>> getPedidoById(@PathVariable int id) {
        return pedidoRepository.findById(id)
                .map(pedidoAssembler::toModel) // Usa el assembler para convertir Pedido a EntityModel
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/pedidos")
    public ResponseEntity<CollectionModel<EntityModel<Pedido>>> getAllPedidos() {
        List<EntityModel<Pedido>> pedidos = pedidoRepository.findAll().stream()
                .map(pedidoAssembler::toModel) // Usa el assembler para cada elemento de la lista
                .collect(Collectors.toList());

        // El CollectionModel se sigue creando aquí para añadir el enlace a la colección completa
        CollectionModel<EntityModel<Pedido>> collectionModel = CollectionModel.of(pedidos,
                linkTo(methodOn(PedidoController.class).getAllPedidos()).withSelfRel());
        
        return ResponseEntity.ok(collectionModel);
    }

    @PostMapping("/pedido")
    public ResponseEntity<EntityModel<Pedido>> createPedido(@RequestBody PedidoDTO pedidoDTO) {
        // --- La lógica de negocio se mantiene igual ---
        Category categoria = categoryRepository.findById(pedidoDTO.getCategoria())
            .orElseThrow(() -> new RuntimeException("Categoría no encontrada"));
        userRepository.findById(pedidoDTO.getUsuarioId())
            .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        Pedido pedido = new Pedido();
        pedido.setNombre(pedidoDTO.getNombre());
        pedido.setCategoria(categoria);
        // ... (resto de la lógica para crear el pedido y sus items)
        if (pedidoDTO.getItems() != null) {
            for (var itemDTO : pedidoDTO.getItems()) {
                Product product = productRepository.findById(itemDTO.getProductId())
                    .orElseThrow(() -> new RuntimeException("Producto no encontrado: " + itemDTO.getProductId()));
                pedido.getItems().add(new PedidoProducto(pedido, product, itemDTO.getCantidad()));
            }
        }
        
        Pedido savedPedido = pedidoRepository.save(pedido);
        
        // --- La creación de la respuesta ahora usa el assembler ---
        EntityModel<Pedido> entityModel = pedidoAssembler.toModel(savedPedido);
        
        return ResponseEntity
                .created(entityModel.getRequiredLink("self").toUri()) // Obtiene el link del modelo ya creado
                .body(entityModel);
    }

    @PutMapping("/pedido/{id}")
    public ResponseEntity<EntityModel<Pedido>> updatePedido(@PathVariable int id, @RequestBody PedidoDTO pedidoDTO) {
        return pedidoRepository.findById(id).map(pedidoExistente -> {
            
            // ... (lógica de negocio para actualizar el pedido se mantiene)
            Category categoria = categoryRepository.findById(pedidoDTO.getCategoria())
                .orElseThrow(() -> new RuntimeException("Categoría no encontrada"));
            userRepository.findById(pedidoDTO.getUsuarioId())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
            pedidoExistente.setNombre(pedidoDTO.getNombre());
            pedidoExistente.setCategoria(categoria);
            pedidoExistente.getItems().clear();
            if (pedidoDTO.getItems() != null) {
                for (var itemDTO : pedidoDTO.getItems()) {
                    Product product = productRepository.findById(itemDTO.getProductId())
                        .orElseThrow(() -> new RuntimeException("Producto no encontrado: " + itemDTO.getProductId()));
                    pedidoExistente.getItems().add(new PedidoProducto(pedidoExistente, product, itemDTO.getCantidad()));
                }
            }
            Pedido updatedPedido = pedidoRepository.save(pedidoExistente);
            EntityModel<Pedido> entityModel = pedidoAssembler.toModel(updatedPedido);
            return ResponseEntity.ok(entityModel);

        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/pedido/{id}")
    public ResponseEntity<Void> deletePedido(@PathVariable int id) {
        return pedidoRepository.findById(id)
                .map(pedido -> {
                    pedidoRepository.delete(pedido);
                    return ResponseEntity.noContent().<Void>build();
                })
                .orElse(ResponseEntity.notFound().build());
    }
}

