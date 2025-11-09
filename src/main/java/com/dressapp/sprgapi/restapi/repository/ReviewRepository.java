package com.dressapp.sprgapi.restapi.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.dressapp.sprgapi.restapi.model.Review;

public interface ReviewRepository extends JpaRepository<Review, Integer> {
    List<Review> findAllByOrderByIdAsc();
}