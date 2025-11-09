
package com.dressapp.sprgapi.restapi.service;

import net.datafaker.Faker;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dressapp.sprgapi.restapi.model.*;
import com.dressapp.sprgapi.restapi.repository.*;

import java.util.*;

@Service
@Transactional
public class DataFakerService {

    private final Faker faker = new Faker(Locale.forLanguageTag("es"));

    @Autowired
    private RolRepository rolRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private PedidoRepository pedidoRepository;

    @Autowired
    private ReviewRepository reviewRepository;

    public void generarDatosFalsos() {
        // 1. Generar Roles
        generarRoles();
        
        // 2. Generar Usuarios
        generarUsuarios(35);

        // 3. Generar Categorías
        generarCategorias();
        
        // 4. Generar Productos
        generarProductos(50);
        
        // 5. Generar Pedidos
        generarPedidos(100);
        
        // 6. Generar Reviews
        generarReviews(90);
    }

    private void generarRoles() {
        String[] tiposRol = {"Administrador", "Supervisor", "Vendedor", "Cliente"};
        
        for (String tipo : tiposRol) {
            if (!rolRepository.findByTipoRol(tipo).isPresent()) {
                Rol rol = new Rol(tipo);
                rolRepository.save(rol);
            }
        }
    }

    private void generarUsuarios(int cantidad) {
        List<Rol> roles = rolRepository.findAll();
        if (roles.isEmpty()) return;
        
        for (int i = 0; i < cantidad; i++) {
            Usuario usuario = new Usuario();
            usuario.setNombre(faker.name().fullName());
            usuario.setEmail(faker.internet().emailAddress());
            usuario.setPassword(faker.internet().password(8, 16));
            usuario.setTelefono(faker.number().numberBetween(100000000, 999999999));
            usuario.setActivo(faker.bool().bool());
            usuario.setRol(roles.get(faker.random().nextInt(roles.size())));
            
            // Verificar email único
            if (userRepository.findByEmail(usuario.getEmail()).isEmpty()) {
                userRepository.save(usuario);
            }
        }
    }

    private void generarCategorias() {
        String[] categoriasRopa = {
            "Camisetas", "Pantalones", "Vestidos", "Chaquetas", 
            "Zapatos", "Accesorios", "Ropa Deportiva", "Ropa Formal"
        };
        
        for (String nombre : categoriasRopa) {
            if (categoryRepository.findByNombre(nombre).isEmpty()) {
                Category categoria = new Category();
                categoria.setNombre(nombre);
                categoryRepository.save(categoria);
            }
        }
    }


    private void generarProductos(int cantidad) {
        List<Category> categorias = categoryRepository.findAll();
        if (categorias.isEmpty()) return;
        
        String[] tiposRopa = {
            "Camiseta", "Pantalón", "Vestido", "Chaqueta", "Zapatos", 
            "Gorro", "Bufanda", "Sudadera", "Falda", "Shorts"
        };
        
        for (int i = 0; i < cantidad; i++) {
            Product producto = new Product();
            producto.setNombre(faker.color().name() + " " + 
                             tiposRopa[faker.random().nextInt(tiposRopa.length)]);
            producto.setCategoria(categorias.get(faker.random().nextInt(categorias.size())).getNombre());
            producto.setPrecio((double) faker.number().numberBetween(10990, 32991));
            producto.setDescripcion(faker.lorem().sentence(10));
            
            productRepository.save(producto);
        }
    }

    private void generarPedidos(int cantidad) {
        List<Category> categorias = categoryRepository.findAll();
        List<Usuario> usuarios = userRepository.findAll();
        List<Product> productos = productRepository.findAll();
        
        if (categorias.isEmpty() || usuarios.isEmpty() || productos.isEmpty()) return;
        
        for (int i = 0; i < cantidad; i++) {
            Pedido pedido = new Pedido();
            pedido.setNombre("Pedido " + faker.commerce().productName());
            pedido.setDescripcion(faker.lorem().sentence(8));
            pedido.setPrecio(faker.number().randomDouble(2, 20, 500));
            pedido.setCategoria(categorias.get(faker.random().nextInt(categorias.size())));
            pedido.setUsuario(usuarios.get(faker.random().nextInt(usuarios.size())));
            
            int cantidadDeProductosDistintos = faker.number().numberBetween(1, 4);
            Set<Product> productosParaEstePedido = new HashSet<>();
            for (int j = 0; j < cantidadDeProductosDistintos; j++) {
                productosParaEstePedido.add(productos.get(faker.random().nextInt(productos.size())));
            }
            for (Product producto : productosParaEstePedido) {
                int cantidadProducto = faker.number().numberBetween(1, 5);
                PedidoProducto pedidoProducto = new PedidoProducto(pedido, producto, cantidadProducto);
                pedido.getItems().add(pedidoProducto);
            }
            
            pedidoRepository.save(pedido);
        }
    }

    private void generarReviews(int cantidad) {
        List<Usuario> usuarios = userRepository.findAll();
        if (usuarios.isEmpty()) return;
        
        String[] nombresReview = {
            "Excelente producto", "Muy satisfecho", "Buena calidad", 
            "Recomendado", "Gran compra", "Perfecto", "Me encanta","Esta bien"
        };
        
        for (int i = 0; i < cantidad; i++) {
            Review review = new Review();
            review.setNombre(nombresReview[faker.random().nextInt(nombresReview.length)]);
            review.setComentario(faker.lorem().sentence(15));
            review.setCalificacion(faker.number().numberBetween(1, 5));
            review.setUsuario(usuarios.get(faker.random().nextInt(usuarios.size())));
            
            reviewRepository.save(review);
        }
    }

    public void limpiarDatos() {
        reviewRepository.deleteAll();
        pedidoRepository.deleteAll();
        productRepository.deleteAll();
        userRepository.deleteAll();
        categoryRepository.deleteAll();
        rolRepository.deleteAll();
    }
}