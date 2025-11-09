package com.dressapp.sprgapi.restapi.assembler;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import com.dressapp.sprgapi.restapi.controller.ReviewController;
import com.dressapp.sprgapi.restapi.model.Review;

@Component
public class ReviewModelAssembler implements RepresentationModelAssembler<Review, EntityModel<Review>> {

@Override
@org.springframework.lang.NonNull
public EntityModel<Review> toModel(@org.springframework.lang.NonNull Review review) {
    return EntityModel.of(review,
        linkTo(methodOn(ReviewController.class).getReviewById(review.getId())).withSelfRel(),
        linkTo(methodOn(ReviewController.class).getAllReviews()).withRel("comentarios")
    );
}
}
