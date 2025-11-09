package com.dressapp.sprgapi.restapi.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.dressapp.sprgapi.restapi.assembler.ReviewModelAssembler;
import com.dressapp.sprgapi.restapi.dto.ReviewDTO;
import com.dressapp.sprgapi.restapi.model.Review;
import com.dressapp.sprgapi.restapi.model.Usuario;
import com.dressapp.sprgapi.restapi.repository.ReviewRepository;
import com.dressapp.sprgapi.restapi.repository.UserRepository;

import jakarta.validation.Valid;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.CollectionModel;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.*;
import io.swagger.v3.oas.annotations.media.*;

@RestController
@RequestMapping("/api/v1")
@Tag(name = "Reseñas", description = "Operaciones CRUD para reviews de productos por usuarios")
public class ReviewController {

    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ReviewModelAssembler reviewAssembler;

    // ─────────────────────────────────────────────────────────────
    // GET: Listar todas las reseñas
    // ─────────────────────────────────────────────────────────────
    @GetMapping("/reviews")
    @Operation(summary = "Listar reseñas", description = "Obtiene todas las reseñas ordenadas por ID")
    @ApiResponse(responseCode = "200", description = "Reseñas obtenidas correctamente",
        content = @Content(array = @ArraySchema(schema = @Schema(implementation = Review.class))))
    public ResponseEntity<CollectionModel<EntityModel<Review>>> getAllReviews() {
        List<EntityModel<Review>> reviews = reviewRepository.findAllByOrderByIdAsc().stream()
                .map(reviewAssembler::toModel)
                .toList();

        return ResponseEntity.ok(
            CollectionModel.of(reviews,
                linkTo(methodOn(ReviewController.class).getAllReviews()).withSelfRel())
        );
    }

    // ─────────────────────────────────────────────────────────────
    // GET: Obtener reseña por ID
    // ─────────────────────────────────────────────────────────────
    @GetMapping("/review/{id}")
    @Operation(summary = "Obtener reseña por ID", description = "Devuelve una reseña según su identificador")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Reseña encontrada",
            content = @Content(schema = @Schema(implementation = Review.class))),
        @ApiResponse(responseCode = "404", description = "Reseña no encontrada")
    })
    public ResponseEntity<EntityModel<Review>> getReviewById(
            @Parameter(description = "ID de la reseña", required = true)
            @PathVariable int id) {
        return reviewRepository.findById(id)
                .map(reviewAssembler::toModel)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // ─────────────────────────────────────────────────────────────
    // POST: Crear nueva reseña
    // ─────────────────────────────────────────────────────────────
    @PostMapping("/review/post")
    @Operation(summary = "Crear reseña", description = "Registra una nueva reseña de un usuario")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Reseña creada correctamente",
            content = @Content(schema = @Schema(implementation = Review.class))),
        @ApiResponse(responseCode = "400", description = "Datos inválidos o usuario no encontrado")
    })
    public ResponseEntity<EntityModel<Review>> insertReview(
            @Parameter(description = "Datos de la reseña", required = true)
            @RequestBody ReviewDTO reviewDTO) {

        Usuario usuario = userRepository.findById(reviewDTO.getUsuarioId()).orElse(null);
        if (usuario == null) {
            return ResponseEntity.badRequest().build();
        }

        Review review = new Review();
        review.setNombre(reviewDTO.getNombre());
        review.setComentario(reviewDTO.getComentario());
        review.setCalificacion(reviewDTO.getCalificacion());
        review.setUsuario(usuario);
        Review savedReview = reviewRepository.save(review);

        return ResponseEntity
                .created(linkTo(methodOn(ReviewController.class).getReviewById(savedReview.getId())).toUri())
                .body(reviewAssembler.toModel(savedReview));
    }

    // ─────────────────────────────────────────────────────────────
    // PUT: Actualizar reseña
    // ─────────────────────────────────────────────────────────────
    @PutMapping("/review/{id}")
    @Operation(summary = "Actualizar reseña", description = "Modifica los datos de una reseña existente")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Reseña actualizada correctamente",
            content = @Content(schema = @Schema(implementation = Review.class))),
        @ApiResponse(responseCode = "400", description = "Datos inválidos o usuario no encontrado"),
        @ApiResponse(responseCode = "404", description = "Reseña no encontrada")
    })
    public ResponseEntity<?> updateReview(
            @Parameter(description = "ID de la reseña a actualizar", required = true)
            @PathVariable int id,
            @Parameter(description = "Datos actualizados de la reseña", required = true)
            @Valid @RequestBody ReviewDTO reviewDTO) {

        return reviewRepository.findById(id)
                .map(existingReview -> {
                    Usuario usuario = userRepository.findById(reviewDTO.getUsuarioId()).orElse(null);
                    if (usuario == null) {
                        return ResponseEntity.badRequest().build();
                    }

                    existingReview.setNombre(reviewDTO.getNombre());
                    existingReview.setComentario(reviewDTO.getComentario());
                    existingReview.setCalificacion(reviewDTO.getCalificacion());
                    existingReview.setUsuario(usuario);
                    Review updatedReview = reviewRepository.save(existingReview);
                    return ResponseEntity.ok(reviewAssembler.toModel(updatedReview));
                }).orElseGet(() -> ResponseEntity.notFound().build());
    }

    // ─────────────────────────────────────────────────────────────
    // DELETE: Eliminar reseña
    // ─────────────────────────────────────────────────────────────
    @DeleteMapping("delReview/{id}")
    @Operation(summary = "Eliminar reseña", description = "Elimina una reseña por ID")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Reseña eliminada correctamente"),
        @ApiResponse(responseCode = "404", description = "Reseña no encontrada")
    })
    public ResponseEntity<Void> deleteReview(
            @Parameter(description = "ID de la reseña a eliminar", required = true)
            @PathVariable int id) {

        if (reviewRepository.existsById(id)) {
            reviewRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }
}

