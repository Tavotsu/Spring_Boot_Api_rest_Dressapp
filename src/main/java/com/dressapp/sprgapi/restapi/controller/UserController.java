package com.dressapp.sprgapi.restapi.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.CollectionModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.dressapp.sprgapi.restapi.model.Usuario;
import com.dressapp.sprgapi.restapi.repository.UserRepository;

import java.util.List;
import java.util.Optional;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.*;
import io.swagger.v3.oas.annotations.media.*;

@RestController
@RequestMapping("/api/usuarios")
@Tag(name = "Usuarios", description = "Operaciones CRUD y gestión de estado para usuarios")
public class UserController {

    @Autowired
    private UserRepository userRepository;

    // ─────────────────────────────────────────────────────────────
    // GET: Listar todos los usuarios
    // ─────────────────────────────────────────────────────────────
    @GetMapping
    @Operation(summary = "Listar usuarios", description = "Obtiene todos los usuarios (activos e inactivos)")
    @ApiResponse(responseCode = "200", description = "Lista de usuarios",
        content = @Content(array = @ArraySchema(schema = @Schema(implementation = Usuario.class))))
    public CollectionModel<EntityModel<Usuario>> obtenerTodosLosUsuarios() {
        List<Usuario> usuarios = userRepository.findAll();
        List<EntityModel<Usuario>> usuariosConLinks = usuarios.stream()
                .map(this::agregarLinksAUsuario)
                .toList();

        return CollectionModel.of(usuariosConLinks)
                .add(linkTo(methodOn(UserController.class).obtenerTodosLosUsuarios()).withSelfRel())
                .add(linkTo(methodOn(UserController.class).crearUsuario(null)).withRel("crearusuario"))
                .add(linkTo(methodOn(UserController.class).obtenerUsuariosActivos()).withRel("usuarioactivos"))
                .add(linkTo(methodOn(UserController.class).obtenerUsuariosInactivos()).withRel("usuarioinactivos"));
    }

    // ─────────────────────────────────────────────────────────────
    // GET: Usuarios activos
    // ─────────────────────────────────────────────────────────────
    @GetMapping("/activos")
    @Operation(summary = "Usuarios activos", description = "Obtiene todos los usuarios con estado activo=true")
    @ApiResponse(responseCode = "200", description = "Lista de usuarios activos",
        content = @Content(array = @ArraySchema(schema = @Schema(implementation = Usuario.class))))
    public CollectionModel<EntityModel<Usuario>> obtenerUsuariosActivos() {
        List<Usuario> usuarios = userRepository.findByActivo(true);
        List<EntityModel<Usuario>> usuariosConLinks = usuarios.stream()
                .map(this::agregarLinksAUsuario)
                .toList();

        return CollectionModel.of(usuariosConLinks)
                .add(linkTo(methodOn(UserController.class).obtenerUsuariosActivos()).withSelfRel())
                .add(linkTo(methodOn(UserController.class).obtenerTodosLosUsuarios()).withRel("todoslos-usuarios"));
    }

    // ─────────────────────────────────────────────────────────────
    // GET: Usuarios inactivos
    // ─────────────────────────────────────────────────────────────
    @GetMapping("/inactivos")
    @Operation(summary = "Usuarios inactivos", description = "Obtiene todos los usuarios con estado activo=false")
    @ApiResponse(responseCode = "200", description = "Lista de usuarios inactivos",
        content = @Content(array = @ArraySchema(schema = @Schema(implementation = Usuario.class))))
    public CollectionModel<EntityModel<Usuario>> obtenerUsuariosInactivos() {
        List<Usuario> usuarios = userRepository.findByActivo(false);
        List<EntityModel<Usuario>> usuariosConLinks = usuarios.stream()
                .map(this::agregarLinksAUsuario)
                .toList();

        return CollectionModel.of(usuariosConLinks)
                .add(linkTo(methodOn(UserController.class).obtenerUsuariosInactivos()).withSelfRel())
                .add(linkTo(methodOn(UserController.class).obtenerTodosLosUsuarios()).withRel("todoslos-usuarios"));
    }

    // ─────────────────────────────────────────────────────────────
    // GET: Usuarios por rol
    // ─────────────────────────────────────────────────────────────
    @GetMapping("/rol/{rolId}")
    @Operation(summary = "Usuarios por rol", description = "Obtiene los usuarios que pertenecen a un rol específico")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Lista de usuarios del rol",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = Usuario.class)))),
        @ApiResponse(responseCode = "404", description = "No se encontraron usuarios para el rol")
    })
    public CollectionModel<EntityModel<Usuario>> obtenerUsuariosPorRol(
            @Parameter(description = "ID del rol", required = true)
            @PathVariable Long rolId) {

        List<Usuario> usuarios = userRepository.findByRolId(rolId);
        List<EntityModel<Usuario>> usuariosConLinks = usuarios.stream()
                .map(this::agregarLinksAUsuario)
                .toList();

        return CollectionModel.of(usuariosConLinks)
            .add(linkTo(methodOn(UserController.class).obtenerUsuariosPorRol(rolId)).withSelfRel())
            .add(linkTo(methodOn(UserController.class).obtenerTodosLosUsuarios()).withRel("todoslos-usuarios"));
    }

    // ─────────────────────────────────────────────────────────────
    // POST: Crear usuario
    // ─────────────────────────────────────────────────────────────
    @PostMapping
    @Operation(summary = "Crear usuario", description = "Registra un nuevo usuario, validando que el email sea único")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Usuario creado",
            content = @Content(schema = @Schema(implementation = Usuario.class))),
        @ApiResponse(responseCode = "400", description = "Email ya existe o datos inválidos")
    })
    public ResponseEntity<EntityModel<Usuario>> crearUsuario(
            @Parameter(description = "Datos del nuevo usuario", required = true)
            @RequestBody Usuario usuario) {

        Optional<Usuario> usuarioExistente = userRepository.findByEmail(usuario.getEmail());
        if (usuarioExistente.isPresent()) {
            return ResponseEntity.badRequest().build();
        }
        Usuario usuarioGuardado = userRepository.save(usuario);
        return ResponseEntity.ok(agregarLinksAUsuario(usuarioGuardado));
    }

    // ─────────────────────────────────────────────────────────────
    // PUT: Actualizar usuario
    // ─────────────────────────────────────────────────────────────
    @PutMapping("/{id}")
    @Operation(summary = "Actualizar usuario", description = "Modifica los datos de un usuario existente")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Usuario actualizado",
            content = @Content(schema = @Schema(implementation = Usuario.class))),
        @ApiResponse(responseCode = "400", description = "Email duplicado"),
        @ApiResponse(responseCode = "404", description = "Usuario no encontrado")
    })
    public ResponseEntity<EntityModel<Usuario>> actualizarUsuario(
            @Parameter(description = "ID del usuario a actualizar", required = true)
            @PathVariable Integer id,
            @Parameter(description = "Nuevos datos del usuario", required = true)
            @RequestBody Usuario usuarioActualizado) {

        Optional<Usuario> usuarioExistente = userRepository.findById(id);
        if (usuarioExistente.isPresent()) {
            Usuario usuario = usuarioExistente.get();

            if (!usuario.getEmail().equals(usuarioActualizado.getEmail())) {
                Optional<Usuario> usuarioConEmail = userRepository.findByEmail(usuarioActualizado.getEmail());
                if (usuarioConEmail.isPresent()) {
                    return ResponseEntity.badRequest().build();
                }
            }
            usuario.setNombre(usuarioActualizado.getNombre());
            usuario.setEmail(usuarioActualizado.getEmail());
            usuario.setTelefono(usuarioActualizado.getTelefono());
            usuario.setRol(usuarioActualizado.getRol());
            Usuario usuarioGuardado = userRepository.save(usuario);
            return ResponseEntity.ok(agregarLinksAUsuario(usuarioGuardado));
        }
        return ResponseEntity.notFound().build();
    }

    // ─────────────────────────────────────────────────────────────
    // PUT: Desactivar usuario
    // ─────────────────────────────────────────────────────────────
    @PutMapping("/{id}/desactivar")
    @Operation(summary = "Desactivar usuario", description = "Marca el usuario como inactivo (soft delete)")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Usuario desactivado",
            content = @Content(schema = @Schema(implementation = Usuario.class))),
        @ApiResponse(responseCode = "404", description = "Usuario no encontrado")
    })
    public ResponseEntity<EntityModel<Usuario>> desactivarUsuario(
            @Parameter(description = "ID del usuario a desactivar", required = true)
            @PathVariable Integer id) {

        Optional<Usuario> usuarioExistente = userRepository.findById(id);
        if (usuarioExistente.isPresent()) {
            Usuario usuario = usuarioExistente.get();
            usuario.setActivo(false);
            Usuario usuarioGuardado = userRepository.save(usuario);
            return ResponseEntity.ok(agregarLinksAUsuario(usuarioGuardado));
        }
        return ResponseEntity.notFound().build();
    }

    // ─────────────────────────────────────────────────────────────
    // PUT: Activar usuario
    // ─────────────────────────────────────────────────────────────
    @PutMapping("/{id}/activar")
    @Operation(summary = "Activar usuario", description = "Vuelve a activar un usuario inactivo")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Usuario activado",
            content = @Content(schema = @Schema(implementation = Usuario.class))),
        @ApiResponse(responseCode = "404", description = "Usuario no encontrado")
    })
    public ResponseEntity<EntityModel<Usuario>> activarUsuario(
            @Parameter(description = "ID del usuario a activar", required = true)
            @PathVariable Integer id) {

        Optional<Usuario> usuarioExistente = userRepository.findById(id);
        if (usuarioExistente.isPresent()) {
            Usuario usuario = usuarioExistente.get();
            usuario.setActivo(true);
            Usuario usuarioGuardado = userRepository.save(usuario);
            return ResponseEntity.ok(agregarLinksAUsuario(usuarioGuardado));
        }
        return ResponseEntity.notFound().build();
    }

    // ─────────────────────────────────────────────────────────────
    // DELETE: Eliminar usuario permanentemente
    // ─────────────────────────────────────────────────────────────
    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar usuario", description = "Elimina un usuario de forma permanente")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Usuario eliminado"),
        @ApiResponse(responseCode = "404", description = "Usuario no encontrado")
    })
    public ResponseEntity<?> eliminarUsuario(
            @Parameter(description = "ID del usuario a eliminar", required = true)
            @PathVariable Integer id) {

        if (userRepository.existsById(id)) {
            userRepository.deleteById(id);
            return ResponseEntity.ok()
                    .header("mensaje", "Usuario eliminado exitosamente")
                    .build();
        }
        return ResponseEntity.notFound().build();
    }

    // ─────────────────────────────────────────────────────────────
    // Método auxiliar para HATEOAS
    // ─────────────────────────────────────────────────────────────
    private EntityModel<Usuario> agregarLinksAUsuario(Usuario usuario) {
        return EntityModel.of(usuario)
            .add(linkTo(methodOn(UserController.class).obtenerUsuariosPorRol(usuario.getRol().getId())).withSelfRel())
            .add(linkTo(methodOn(UserController.class).obtenerTodosLosUsuarios()).withRel("todoslos-usuarios"))
            .add(linkTo(methodOn(UserController.class).actualizarUsuario(usuario.getId(), null)).withRel("actualizar"));
    }
}
