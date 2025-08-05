package com.sam.flipcart.services;

import com.sam.flipcart.entities.User;
import com.sam.flipcart.entities.Product;
import com.sam.flipcart.entities.Wishlist;
import com.sam.flipcart.dao.WishlistRepository;
import com.sam.flipcart.dao.UserRepository;
import com.sam.flipcart.dao.ProductRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class WishlistService {

    @Autowired
    private WishlistRepository wishlistRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProductRepository productRepository;

    // Add to wishlist
    public void addToWishlist(int userId, Long productId) {
        User user = userRepository.findById(userId)
                        .orElseThrow(() -> new RuntimeException("User not found"));
        Product product = productRepository.findById(productId)
                        .orElseThrow(() -> new RuntimeException("Product not found"));

        boolean alreadyExists = wishlistRepository.existsByUserAndProduct(user, product);
        if (!alreadyExists) {
            Wishlist wishlistItem = new Wishlist(user, product);
            wishlistRepository.save(wishlistItem);
        }
    }

    // Remove from wishlist
    public void removeFromWishlist(int userId, Long productId) {
        User user = userRepository.findById(userId)
                        .orElseThrow(() -> new RuntimeException("User not found"));
        Product product = productRepository.findById(productId)
                        .orElseThrow(() -> new RuntimeException("Product not found"));

      
        wishlistRepository.deleteByUserAndProduct(user, product);
    }

    // Get all wishlist items of a user
    public List<Wishlist> getUserWishlist(int userId) {
        User user = userRepository.findById(userId)
                        .orElseThrow(() -> new RuntimeException("User not found"));
        return wishlistRepository.findByUser(user);
    }

    // Check if product is in wishlist
    public boolean isProductInWishlist(int userId, Long productId) {
        User user = userRepository.findById(userId)
                        .orElseThrow(() -> new RuntimeException("User not found"));
        Product product = productRepository.findById(productId)
                        .orElseThrow(() -> new RuntimeException("Product not found"));

        return wishlistRepository.existsByUserAndProduct(user, product);
    }
}
