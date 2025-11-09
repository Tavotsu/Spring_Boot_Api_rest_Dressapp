package com.dressapp.sprgapi.restapi.assembler;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import com.dressapp.sprgapi.restapi.controller.CategoryController;
import com.dressapp.sprgapi.restapi.model.Category;

@Component
public class CategoryModelAssembler implements RepresentationModelAssembler<Category, EntityModel<Category>> {

    @Override
    @org.springframework.lang.NonNull
    public EntityModel<Category> toModel(@org.springframework.lang.NonNull Category category) {
        return EntityModel.of(category,
                linkTo(methodOn(CategoryController.class).getCategoryById(category.getId())).withSelfRel(),
                linkTo(methodOn(CategoryController.class).getAllCategories()).withRel("categorias")
        );
    }
}
