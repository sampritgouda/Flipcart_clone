package com.sam.flipcart.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import com.sam.flipcart.dao.WishlistRepository;
import com.sam.flipcart.entities.Product;
import com.sam.flipcart.entities.User;
import com.sam.flipcart.entities.Wishlist;
import com.sam.flipcart.services.WishlistService;

import jakarta.servlet.http.HttpSession;

@Controller
public class WishlistController {
	
	@Autowired
	private WishlistService wishlistService;
	
	@Autowired
	private WishlistRepository wishlistRepository;

	@PostMapping("/wishlist/add/{productId}")
	@ResponseBody
	public ResponseEntity<String> addToWishlist(@PathVariable Long productId, HttpSession session) {
	    User user = (User) session.getAttribute("user");
	    if (user == null) {
	        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Please login to add to wishlist.");
	    }
	    int userId = user.getId();

	    try {
	        wishlistService.addToWishlist(userId, productId);
	        return ResponseEntity.ok("Added to wishlist");
	    } catch (Exception e) {
	        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error");
	    }
	}
	
	@PostMapping("/wishlist/remove/{productId}")
	@ResponseBody
	public ResponseEntity<String> removeFromWishlist(@PathVariable Long productId, HttpSession session) {
	    User user = (User) session.getAttribute("user");
	    if (user == null) {
	        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Please login to remove from wishlist.");
	    }
	    int userId = user.getId();

	    try {
	        wishlistService.removeFromWishlist(userId, productId);
	        return ResponseEntity.ok("Removed from wishlist");
	    } catch (Exception e) {
	    	e.printStackTrace();
	        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error removing from wishlist");
	    }
	}
	
	
	 @GetMapping("/profile/wishlist")
	    public String viewWishlist(HttpSession session, Model model) {
	        User user = (User) session.getAttribute("user");
	        if (user == null) {
	            return "redirect:/login"; // redirect if user not logged in
	        }

	        List<Wishlist> wishlistItems = wishlistRepository.findByUser(user);
	        wishlistItems.forEach(e->System.out.println(e));
	        model.addAttribute("wishlistItems", wishlistItems);
	        model.addAttribute("section", "wishlist");
	        model.addAttribute("css", "profile");
	        return "profile";
	    }


}
