package com.sam.flipcart.controller;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.sam.flipcart.entities.Product;
import com.sam.flipcart.services.CategoryService;
import com.sam.flipcart.services.ProductService;

@Controller
public class SortController {

	@Autowired
	private CategoryService categoryService;
	
	@Autowired
	private ProductService productService;
	
	@GetMapping("/sort")
	public String search(@RequestParam("query") String query,
	                     @RequestParam(value = "sort", required = false) String sort,
	                     @RequestParam(value = "minPrice", required = false) Double minPrice,
	                     @RequestParam(value = "maxPrice", required = false) Double maxPrice,
	                     @RequestParam(value = "minRating", required = false) Double minRating,
	                     Model model) {

	    List<Product> baseProducts;

	    if (categoryService.isCategory(query)) {
	        baseProducts = productService.findProductsByCategoryName(query);
	    } else {
	        baseProducts = productService.findProductsByName(query);
	    }

	    // Manual filtering without stream
	    List<Product> filteredProducts = new ArrayList<>();
	    for (Product p : baseProducts) {
	        boolean include = true;

	        if (minPrice != null && p.getPrice() < minPrice) include = false;
	        if (maxPrice != null && p.getPrice() > maxPrice) include = false;
	        if (minRating != null && p.getRating() < minRating) include = false;

	        if (include) filteredProducts.add(p);
	    }

	    // Manual sorting
	    if ("priceAsc".equals(sort)) {
	        Collections.sort(filteredProducts, new Comparator<Product>() {
	            public int compare(Product p1, Product p2) {
	                return Double.compare(p1.getPrice(), p2.getPrice());
	            }
	        });
	    } else if ("priceDesc".equals(sort)) {
	        Collections.sort(filteredProducts, new Comparator<Product>() {
	            public int compare(Product p1, Product p2) {
	                return Double.compare(p2.getPrice(), p1.getPrice());
	            }
	        });
	    } else if ("ratingDesc".equals(sort)) {
	        Collections.sort(filteredProducts, new Comparator<Product>() {
	            public int compare(Product p1, Product p2) {
	                return Double.compare(p2.getRating(), p1.getRating());
	            }
	        });
	    }

	    model.addAttribute("products", filteredProducts);
	    model.addAttribute("searchQuery", query);
	    model.addAttribute("css", "search_results");
	    model.addAttribute("sort", sort);
	    model.addAttribute("minPrice", minPrice);
	    model.addAttribute("maxPrice", maxPrice);
	    model.addAttribute("minRating", minRating);

	    return "Search_Results";
	}

}
