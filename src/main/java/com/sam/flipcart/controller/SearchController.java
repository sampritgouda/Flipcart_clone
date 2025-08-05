package com.sam.flipcart.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import org.springframework.web.bind.annotation.RestController;

import com.sam.flipcart.services.CategoryService;
import com.sam.flipcart.services.ProductService;

@RestController
public class SearchController {
	
	@Autowired
	private ProductService productService;
	
	@Autowired
	private CategoryService categoryService;

	@GetMapping("/search")
	public List<Map<String, String>> searchSuggestions(@RequestParam String query) {
	    List<String> productNames = productService.findProductNamesByKeyword(query);
	    List<String> categoryNames = categoryService.findCategoryNamesByKeyword(query);
	    productNames.forEach(e->System.out.println(e));
	    categoryNames.forEach(e->System.out.println(e));

	    List<Map<String, String>> suggestions = new ArrayList<>();

	    // Add all products
	    for (String product : productNames) {
	        Map<String, String> item = new HashMap<>();
	        item.put("name", product);
	        item.put("type", "product");
	        suggestions.add(item);
	    }

	    // Add all categories
	    for (String category : categoryNames) {
	        Map<String, String> item = new HashMap<>();
	        item.put("name", category);
	        item.put("type", "category");
	        suggestions.add(item);
	    }

	    return suggestions;
	}

	}