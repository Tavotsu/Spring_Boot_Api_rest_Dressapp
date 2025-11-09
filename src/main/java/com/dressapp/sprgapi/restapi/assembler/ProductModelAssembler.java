package com.dressapp.sprgapi.restapi.assembler;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import com.dressapp.sprgapi.restapi.controller.ProductController;
import com.dressapp.sprgapi.restapi.model.Product;

import org.springframework.lang.NonNull;

@Component
public class ProductModelAssembler implements RepresentationModelAssembler<Product, EntityModel<Product>> {
    @Override
    @NonNull
    public EntityModel<Product> toModel(@NonNull Product product) {
        return EntityModel.of(product,
                linkTo(methodOn(ProductController.class).getProductById(product.getId())).withSelfRel(),
                linkTo(methodOn(ProductController.class).getAllProducts()).withRel("productos"),
                linkTo(methodOn(ProductController.class).getProductsByCategoria(product.getCategoria())).withRel("productos por categoria")
        );
    }    
}


