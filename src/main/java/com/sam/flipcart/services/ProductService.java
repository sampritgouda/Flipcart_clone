package com.sam.flipcart.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sam.flipcart.dao.ProductRepository;
import com.sam.flipcart.entities.Category;
import com.sam.flipcart.entities.Product;

@Service
public class ProductService {

	@Autowired
	private ProductRepository productRepository;
	
	public List<Product> getAllProducts()
	{
		return productRepository.findAll();
		
	}
	
	public List<Product> getProductsBycategory(long categoryId)
	{
		return productRepository.findByCategoryId(categoryId);
	}
	
	public Product getProductById(long id)
	{
		return productRepository.getById(id);
	}
	public List<Product> getProductsByCategory(Category category) {
	    return productRepository.findByCategory(category);
	}

	
	public List<String> findProductNamesByKeyword(String key)
	{
		return productRepository.findProductNamesByKeyword(key);
	}

	public List<Product> findProductsByName(String query) {
		return productRepository.findByNameContainingIgnoreCase(query);
	}


	public List<Product> findProductsByCategoryName(String categoryName) {
	    return productRepository.findByCategory_NameIgnoreCase(categoryName);
	}

	public List<Product> getProductsByIds(List<Long> productIds) {
		
		return productRepository.findAllById(productIds);
	}

	public Long countAll() {
		// TODO Auto-generated method stub
		return productRepository.count();
	}

	public void saveProduct(Product product) {
		productRepository.save(product);
		
	}

	public void deleteproduct(Product product) {
		productRepository.delete(product);
		
	}

	

}
