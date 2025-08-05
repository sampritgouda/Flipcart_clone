package com.sam.flipcart.dao;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.sam.flipcart.entities.Category;

public interface CategoryRepository extends JpaRepository<Category, Long>{

	 @Query("SELECT DISTINCT c.name FROM Category c WHERE LOWER(c.name) LIKE LOWER(CONCAT('%', :keyword, '%'))")
	    List<String> findDistinctCategoryNamesByKeyword(@Param("keyword") String keyword);


	 @Query("SELECT c.name FROM Category c")
	    List<String> getAllCategoryNames();
}
