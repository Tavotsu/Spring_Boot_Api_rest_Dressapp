package com.dressapp.sprgapi.restapi.controller;

// Hecho por Gustavo Santana

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.dressapp.sprgapi.restapi.assembler.CategoryModelAssembler;
import com.dressapp.sprgapi.restapi.model.Category;
import com.dressapp.sprgapi.restapi.repository.CategoryRepository;

// ────────────────────────────────────────────────────────────────────────────────
// Swagger / OpenAPI imports
// ────────────────────────────────────────────────────────────────────────────────
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/v1")
@Tag(name = "Categorías", //
     description = "Operaciones CRUD para entidades Category")
public class CategoryController {

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private CategoryModelAssembler assembler;

    // GET: Listar todo con HATEOAS
    @GetMapping("/categories")
    public ResponseEntity<CollectionModel<EntityModel<Category>>> getAllCategories() {
        List<EntityModel<Category>> categories = categoryRepository.findAllByOrderByIdAsc()
                .stream()
                .map(assembler::toModel)
                .collect(Collectors.toList());

        CollectionModel<EntityModel<Category>> collectionModel = CollectionModel.of(categories,
                linkTo(methodOn(CategoryController.class).getAllCategories()).withSelfRel());

        return new ResponseEntity<>(collectionModel, HttpStatus.OK);
    }

    // GET: Buscar por ID con HATEOAS
    @GetMapping("/category/{id}")
    public ResponseEntity<EntityModel<Category>> getCategoryById(@PathVariable int id) {
        return categoryRepository.findById(id)
                .map(category -> new ResponseEntity<>(assembler.toModel(category), HttpStatus.OK))
                .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    // POST: Crear categoría con HATEOAS
    @PostMapping("/category")
    public ResponseEntity<EntityModel<Category>> insertCategory(@RequestBody Category category) {
        Category savedCategory = categoryRepository.save(category);
        EntityModel<Category> entityModel = assembler.toModel(savedCategory);
        return new ResponseEntity<>(entityModel, HttpStatus.CREATED);
    }

    //  PUT: Actualizar categoría con HATEOAS
    @PutMapping("/category/{id}")
    public ResponseEntity<EntityModel<Category>> updateCategory(@PathVariable int id, @RequestBody Category categoryUpdated) {
        return categoryRepository.findById(id)
                .map(categoryExistent -> {
                    categoryExistent.setNombre(categoryUpdated.getNombre());
                    Category updated = categoryRepository.save(categoryExistent);
                    return new ResponseEntity<>(assembler.toModel(updated), HttpStatus.OK);
                })
                .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    // DELETE: Eliminar categoría
    @DeleteMapping("/category/{id}")
    public ResponseEntity<Void> deleteCategory(@PathVariable int id) {
        if (categoryRepository.existsById(id)) {
            categoryRepository.deleteById(id);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }
}

