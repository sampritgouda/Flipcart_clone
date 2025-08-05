package com.sam.flipcart.dao;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.sam.flipcart.entities.Category;
import com.sam.flipcart.entities.Product;

public interface ProductRepository extends JpaRepository<Product, Long> {

	public List<Product> findByCategoryId(long categoryId);
	List<Product> findByCategory(Category category);
	
	 @Query("SELECT p.name FROM Product p WHERE LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%'))")
	  List<String> findProductNamesByKeyword(@Param("keyword") String keyword);
	 
	public List<Product> findByNameContainingIgnoreCase(String query);
	
	 List<Product> findByCategory_NameIgnoreCase(String name);
}
