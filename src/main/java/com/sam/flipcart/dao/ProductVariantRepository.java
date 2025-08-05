package com.sam.flipcart.dao;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.sam.flipcart.entities.Variant;


public interface ProductVariantRepository extends JpaRepository<Variant, Long> {

	 List<Variant> findByProductId(Long productId);
}
