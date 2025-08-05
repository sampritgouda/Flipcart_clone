package com.sam.flipcart.controller;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sam.flipcart.dao.CategoryRepository;
import com.sam.flipcart.dao.ProductRepository;
import com.sam.flipcart.dao.ProductVariantRepository;
import com.sam.flipcart.entities.Category;
import com.sam.flipcart.entities.Product;
import com.sam.flipcart.entities.Variant;
import com.sam.flipcart.services.CategoryService;
import com.sam.flipcart.services.ProductService;
import com.sam.flipcart.services.VariantService;



@Controller
@RequestMapping("/admin/product")
public class AdminProductController {

    @Autowired
    private ProductService productService;

    @Autowired
    private CategoryService categoryService;
    @Autowired
    private CategoryRepository categoryRepository;
    
    @Autowired
    private ProductVariantRepository productVariantRepository;
    
    @Autowired
    private ProductRepository productRepository;
    
    @Autowired
    private VariantService variantService;

    @GetMapping
    public String viewProducts(Model model) {
        model.addAttribute("products", productService.getAllProducts());
        model.addAttribute("categories", categoryService.getAllCategories());
        
        model.addAttribute("css","admin-product");
        return "admin/admin-products";
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("product", new Product());
        model.addAttribute("categories", categoryService.getAllCategories());
        model.addAttribute("css","add-product");
        return "admin/add-product";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        Product product = productService.getProductById(id);
        model.addAttribute("product", product);
        model.addAttribute("categories", categoryService.getAllCategories());
        model.addAttribute("css","add-product");
        return "admin/add-product";
    }
    @PostMapping("/save")
    @ResponseBody
    public ResponseEntity<String> saveProduct(@RequestBody Map<String, Object> requestData) {
        try {
            ObjectMapper mapper = new ObjectMapper();

            // Convert `product` map to Product object
            Product product = mapper.convertValue(requestData.get("product"), Product.class);

            // Get categoryId separately
            Long categoryId = Long.parseLong(requestData.get("categoryId").toString());
            Category category = categoryRepository.findById(categoryId)
                    .orElseThrow(() -> new RuntimeException("Category not found"));

            product.setCategory(category);
            productService.saveProduct(product);

            return ResponseEntity.ok("Product saved successfully");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Failed to save: " + e.getMessage());
        }
    }



    @PostMapping("/delete/{id}")
    public String deleteProduct(@PathVariable Long id) {
        Product product = productService.getProductById(id);
        productService.deleteproduct(product);
        return "redirect:/admin/product";
    }
    
    
    @GetMapping("/{productId}/variants")
    public String showVariants(@PathVariable Long productId, Model model) {
        Product product = productService.getProductById(productId);
        List<Variant> variants = productVariantRepository.findByProductId(productId);

        model.addAttribute("product", product);
        model.addAttribute("variants", variants);
        model.addAttribute("css","variants");
        return "admin/variants"; // Thymeleaf page
    }
    
    @PostMapping("/{productId}/variants/add")
    @ResponseBody
    public ResponseEntity<String> saveVariant(
            @PathVariable Long productId,
            @RequestBody Variant variant) {
        try {
            // Fetch the product
            Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

            // Set product in variant
            variant.setProduct(product);

            // Save the variant
            productVariantRepository.save(variant);

            return ResponseEntity.ok("Variant saved successfully");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body("Failed to save variant: " + e.getMessage());
        }
    }

    
    
    @PostMapping("/{productId}/variants/delete/{variantId}")
    @ResponseBody
    public ResponseEntity<String> deleteVariant(
            @PathVariable Long productId,
            @PathVariable Long variantId) {

        try {
            // Optional: check if product exists
            Optional<Product> productOpt = productRepository.findById(productId);
            if (!productOpt.isPresent()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Product not found.");
            }

            // Optional: check if variant belongs to the product
            Optional<Variant> variantOpt = productVariantRepository.findById(variantId);
            if (!variantOpt.isPresent()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Variant not found.");
            }

            Variant variant = variantOpt.get();
            if (!variant.getProduct().getId().equals(productId)) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Variant does not belong to this product.");
            }

            // Delete variant
            productVariantRepository.deleteById(variantId);

            return ResponseEntity.ok("Variant deleted successfully.");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Failed to delete variant: " + e.getMessage());
        }
    }
    
    
    @PostMapping("/{productId}/variants/update/{variantId}")
    public ResponseEntity<?> updateVariant(@PathVariable Long productId,
                                           @PathVariable Long variantId,
                                           @RequestBody Variant updatedData) {
        Optional<Variant> variantOpt = productVariantRepository.findById(variantId);
        if (variantOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Variant not found");
        }

        Variant variant = variantOpt.get();
        int oldstock = variant.getStock();
        variant.setColor(updatedData.getColor());
        variant.setSize(updatedData.getSize());
        variant.setVariantPrice(updatedData.getVariantPrice());
        variant.setDiscount(updatedData.getDiscount());
        variant.setStock(updatedData.getStock());

        

        variantService.updatevariant(variant,oldstock);
        return ResponseEntity.ok("Variant updated successfully");
    }



}
