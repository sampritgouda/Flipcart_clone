package com.sam.flipcart.controller;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sam.flipcart.dao.ProductRepository;
import com.sam.flipcart.dao.ProductVariantRepository;

import com.sam.flipcart.entities.Category;
import com.sam.flipcart.entities.Product;
import com.sam.flipcart.entities.User;
import com.sam.flipcart.entities.Variant;
import com.sam.flipcart.services.CategoryService;
import com.sam.flipcart.services.ProductService;
import com.sam.flipcart.services.UserService;
import com.sam.flipcart.services.WishlistService;

import jakarta.mail.Session;
import jakarta.servlet.http.HttpSession;


@Controller
public class HomeController {
	
	@Autowired
	private ProductService productService;
	
	@Autowired
	private CategoryService categoryService;
	
	@Autowired
	private ProductVariantRepository productVariantRepository;
	
	@Autowired
	private UserService userService;
	
	@Autowired
	private WishlistService wishlistService;

	 @GetMapping("/home")
	    public String showHome(Model model) {
	       
	        return "redirect:/category";
	    }
	 
	 @GetMapping("/")
	 public String autoLogin( HttpSession session,
             @CookieValue(value = "user_email", defaultValue = "") String email,
             @CookieValue(value = "user_password", defaultValue = "") String password)
	 {
		 if (!email.isEmpty() && password.equals("otp-auth")) {
		        User user = userService.findByEmail(email);
		        if (user != null) {
		            session.setAttribute("user", user);
		            
		        }
		       if(user.getRole().equals("ROLE_ADMIN"))
		       {
		    	   return "redirect:/admin/dashboard";
		       }
		       else if(user.getRole().equals("ROLE_AGENT"))
		       {
		    	   return "redirect:/agent/dashboard";
		       }
		    }
		 return "redirect:/category";

	 }
	 
	    @GetMapping("/category")
	    public String showHomePage(Model model) {
	        List<Category> categories = categoryService.getAllCategories(); // custom method to fetch products eagerly
	        model.addAttribute("categories", categories);
	        model.addAttribute("css", "categories"); // for styling
	        return "categories";
	    }


	   
	    
	 
	    
	    @GetMapping("/product/{id}")
	    public String getProductDetails(@PathVariable Long id, Model model, HttpSession session) {
	    	User user = (User)session.getAttribute("user");
	    	boolean iswishlist = false;
	    	if(user!=null)
	    	{
	    		 iswishlist = wishlistService.isProductInWishlist(user.getId(), id);
	    	}
	        Product product = productService.getProductById(id);
	        List<Variant> variants = productVariantRepository.findByProductId(id);

	        Category category = product.getCategory(); // assuming Product has getCategory() returning Category object

	        List<Product> similarProducts = productService.getProductsByCategory(category);
	       
	        similarProducts.removeIf(p -> p.getId().equals(product.getId())); // exclude the current product
	        
	        Set<String> colors = variants.stream()
	                .map(Variant::getColor)
	                .filter(Objects::nonNull)
	                .collect(Collectors.toCollection(LinkedHashSet::new));
	        

	            Set<String> sizes = variants.stream()
	                .map(Variant::getSize)
	                .filter(Objects::nonNull)
	                .collect(Collectors.toCollection(LinkedHashSet::new));
	            
	            ObjectMapper mapper = new ObjectMapper();
	            try {
					String variantsJson = mapper.writeValueAsString(variants);
					System.out.println(variantsJson);
				    model.addAttribute("variantsJson", variantsJson);
				} catch (JsonProcessingException e) {
					
					e.printStackTrace();
				}

	        model.addAttribute("product", product);
	        model.addAttribute("variants", variants);
	        model.addAttribute("similarProducts", similarProducts);
	        model.addAttribute("css", "product-details");
	        model.addAttribute("colors", colors);
	        model.addAttribute("sizes", sizes);
	        model.addAttribute("iswishlist", iswishlist);
	        
	        return "product-details";
	    }


	    
	    @GetMapping("/search/product")
	    public String showSearchResults(@RequestParam String name, Model model) {
	        List<Product> matchedProducts = productService.findProductsByName(name);
	       
	        model.addAttribute("products", matchedProducts);
	        model.addAttribute("searchQuery", name);
	        model.addAttribute("css","search_results");
	        return "Search_Results"; 
	    }
	    @GetMapping("/search/category")
	    public String showSearchResultsByCategory(@RequestParam String name, Model model) {
	    	List<Product> matchedProducts = productService.findProductsByCategoryName(name);

	    	matchedProducts.forEach(e->System.out.println(e));
	    	
	    	model.addAttribute("products", matchedProducts);
	    	model.addAttribute("searchQuery", name);
	    	model.addAttribute("css","search_results");
	    	return "Search_Results"; 
	    }

	    


}
