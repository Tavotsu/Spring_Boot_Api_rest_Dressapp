package com.dressapp.sprgapi.restapi.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.CollectionModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.dressapp.sprgapi.restapi.model.Rol;
import com.dressapp.sprgapi.restapi.repository.RolRepository;

import java.util.List;
import java.util.Optional;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.*;
import io.swagger.v3.oas.annotations.media.*;

@RestController
@RequestMapping("/api/roles")
@Tag(name = "Roles", description = "Operaciones CRUD para la gestión de roles de usuarios")
public class RolController {

    @Autowired
    private RolRepository rolRepository;

    // ─────────────────────────────────────────────────────────────
    // GET: Obtener todos los roles
    // ─────────────────────────────────────────────────────────────
    @GetMapping
    @Operation(summary = "Listar todos los roles", description = "Retorna todos los roles existentes con enlaces HATEOAS")
    @ApiResponse(responseCode = "200", description = "Lista de roles",
        content = @Content(array = @ArraySchema(schema = @Schema(implementation = Rol.class))))
    public CollectionModel<EntityModel<Rol>> obtenerTodosLosRoles() {
        List<Rol> roles = rolRepository.findAll();
        List<EntityModel<Rol>> rolesConLinks = roles.stream()
                .map(rol -> EntityModel.of(rol)
                        .add(linkTo(methodOn(RolController.class).obtenerRolPorId(rol.getId())).withSelfRel())
                        .add(linkTo(methodOn(RolController.class).obtenerTodosLosRoles()).withRel("todos-losroles")))
                .toList();
        return CollectionModel.of(rolesConLinks)
                .add(linkTo(methodOn(RolController.class).obtenerTodosLosRoles()).withSelfRel())
                .add(linkTo(methodOn(RolController.class).crearRol(null)).withRel("crearrol"));
    }

    // ─────────────────────────────────────────────────────────────
    // GET: Obtener rol por ID
    // ─────────────────────────────────────────────────────────────
    @GetMapping("/{id}")
    @Operation(summary = "Obtener rol por ID", description = "Devuelve los datos de un rol específico")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Rol encontrado",
            content = @Content(schema = @Schema(implementation = Rol.class))),
        @ApiResponse(responseCode = "404", description = "Rol no encontrado")
    })
    public ResponseEntity<EntityModel<Rol>> obtenerRolPorId(
            @Parameter(description = "ID del rol", required = true)
            @PathVariable Long id) {

        Optional<Rol> rol = rolRepository.findById(id);
        if (rol.isPresent()) {
            EntityModel<Rol> rolConLinks = EntityModel.of(rol.get())
                    .add(linkTo(methodOn(RolController.class).obtenerRolPorId(id)).withSelfRel())
                    .add(linkTo(methodOn(RolController.class).obtenerTodosLosRoles()).withRel("todos-losroles"))
                    .add(linkTo(methodOn(RolController.class).actualizarRol(id, null)).withRel("actualizar"))
                    .add(linkTo(methodOn(RolController.class).eliminarRol(id)).withRel("eliminar"));
            return ResponseEntity.ok(rolConLinks);
        }
        return ResponseEntity.notFound().build();
    }

    // ─────────────────────────────────────────────────────────────
    // POST: Crear nuevo rol
    // ─────────────────────────────────────────────────────────────
    @PostMapping
    @Operation(summary = "Crear rol", description = "Crea un nuevo rol en el sistema")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Rol creado",
            content = @Content(schema = @Schema(implementation = Rol.class))),
        @ApiResponse(responseCode = "400", description = "Datos inválidos")
    })
    public EntityModel<Rol> crearRol(
            @Parameter(description = "Datos del nuevo rol", required = true)
            @RequestBody Rol rol) {

        Rol rolGuardado = rolRepository.save(rol);
        return EntityModel.of(rolGuardado)
            .add(linkTo(methodOn(RolController.class).obtenerRolPorId(rolGuardado.getId())).withSelfRel())
            .add(linkTo(methodOn(RolController.class).obtenerTodosLosRoles()).withRel("todos-losroles"))
            .add(linkTo(methodOn(RolController.class).actualizarRol(rolGuardado.getId(), null)).withRel("actualizar"))
            .add(linkTo(methodOn(RolController.class).eliminarRol(rolGuardado.getId())).withRel("eliminar"));
    }

    // ─────────────────────────────────────────────────────────────
    // PUT: Actualizar rol
    // ─────────────────────────────────────────────────────────────
    @PutMapping("/{id}")
    @Operation(summary = "Actualizar rol", description = "Modifica los datos de un rol existente")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Rol actualizado",
            content = @Content(schema = @Schema(implementation = Rol.class))),
        @ApiResponse(responseCode = "404", description = "Rol no encontrado")
    })
    public ResponseEntity<EntityModel<Rol>> actualizarRol(
            @Parameter(description = "ID del rol a actualizar", required = true)
            @PathVariable Long id,
            @Parameter(description = "Nuevos datos del rol", required = true)
            @RequestBody Rol rolActualizado) {

        Optional<Rol> rolExistente = rolRepository.findById(id);
        if (rolExistente.isPresent()) {
            Rol rol = rolExistente.get();
            rol.setTipoRol(rolActualizado.getTipoRol());
            Rol rolGuardado = rolRepository.save(rol);
            EntityModel<Rol> rolConLinks = EntityModel.of(rolGuardado)
                .add(linkTo(methodOn(RolController.class).obtenerRolPorId(id)).withSelfRel())
                .add(linkTo(methodOn(RolController.class).obtenerTodosLosRoles()).withRel("todos-losroles"))
                .add(linkTo(methodOn(RolController.class).eliminarRol(id)).withRel("eliminar"));
            return ResponseEntity.ok(rolConLinks);
        }
        return ResponseEntity.notFound().build();
    }

    // ─────────────────────────────────────────────────────────────
    // DELETE: Eliminar rol
    // ─────────────────────────────────────────────────────────────
    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar rol", description = "Elimina un rol del sistema si existe")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Rol eliminado"),
        @ApiResponse(responseCode = "404", description = "Rol no encontrado")
    })
    public ResponseEntity<?> eliminarRol(
            @Parameter(description = "ID del rol a eliminar", required = true)
            @PathVariable Long id) {

        if (rolRepository.existsById(id)) {
            rolRepository.deleteById(id);
            return ResponseEntity.ok()
                    .header("mensaje", "Rol eliminado exitosamente")
                    .build();
        }
        return ResponseEntity.notFound().build();
    }
}

