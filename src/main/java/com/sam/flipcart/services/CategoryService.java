package com.sam.flipcart.services;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import com.sam.flipcart.dao.CategoryRepository;
import com.sam.flipcart.dao.ProductRepository;
import com.sam.flipcart.entities.Category;
import com.sam.flipcart.entities.Product;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;

    CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

	public List<Category> getAllCategories()
	{
		return categoryRepository.findAll();
	}
	
	public List<String> findCategoryNamesByKeyword(String keyword) {
	    return categoryRepository.findDistinctCategoryNamesByKeyword(keyword);
	}

	public boolean isCategory(String name) {
	    List<String> categories = categoryRepository.getAllCategoryNames();
	    for (String category : categories) {
	        if (category.equalsIgnoreCase(name)) {
	            return true;
	        }
	    }
	    return false;
	}

	public Object findById(Long categoryId) {
		return categoryRepository.findById(categoryId);
	}

	
}
