package com.sam.flipcart.controller;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.sam.flipcart.entities.Cart;
import com.sam.flipcart.entities.CartItem;
import com.sam.flipcart.entities.Product;
import com.sam.flipcart.services.CookieUtil;

import com.sam.flipcart.services.ProductService;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;





@Controller
public class CartController {

    @Autowired
    private ProductService productService;
    
    
    private Cart getCartFromCookie(HttpServletRequest request) throws Exception {
        for (Cookie c : request.getCookies()) {
            if ("cart".equals(c.getName())) {
                return CookieUtil.deserialize(c, Cart.class);
            }
        }
        return new Cart();
    }

    private void saveCartToCookie(Cart cart, HttpServletResponse response) throws Exception {
        Cookie cookie = new Cookie("cart", CookieUtil.serialize(cart));
        cookie.setMaxAge(7 * 24 * 60 * 60);
        cookie.setPath("/");
        response.addCookie(cookie);
    }


    @GetMapping("/add-to-cart/{productId}")
    public String addToCart(@PathVariable Long productId,
                            HttpServletRequest request,
                            HttpServletResponse response) throws IOException, ClassNotFoundException {
        
        Cart cart = null;
        Cookie[] cookies = request.getCookies();

        if (cookies != null) {
            for (Cookie c : cookies) {
                if ("cart".equals(c.getName())) {
                    cart = CookieUtil.deserialize(c, Cart.class);
                    break;
                }
            }
        }

        if (cart == null) {
            cart = new Cart();
        }

        Product product = productService.getProductById(productId);
        boolean itemExists = false;

        // Check if item already in cart
        for (CartItem existingItem : cart.getItems()) {
            if (existingItem.getProductId().equals(productId)) {
                existingItem.setQuantity(existingItem.getQuantity() + 1);
                existingItem.updateTotalPrice(product.getDiscountedPrice());
                itemExists = true;
                break;
            }
        }

        // If item is not yet in cart
        if (!itemExists) {
            CartItem newItem = new CartItem();
            newItem.setProductId(product.getId());
            newItem.setQuantity(1);
            newItem.updateTotalPrice(product.getDiscountedPrice());
            cart.getItems().add(newItem);
        }

        // Save updated cart into cookie
        Cookie cookie = new Cookie("cart", CookieUtil.serialize(cart));
        cookie.setMaxAge(7 * 24 * 60 * 60); // 7 days
        cookie.setPath("/");
        response.addCookie(cookie);

        return "redirect:/product/"+productId;
    }

    @GetMapping("/cart")
    public String showCart(HttpServletRequest request, Model model) throws IOException, ClassNotFoundException {
        Cart cart = new Cart();
        Cookie[] cookies = request.getCookies();

        if (cookies != null) {
            for (Cookie c : cookies) {
                if ("cart".equals(c.getName())) {
                    cart = CookieUtil.deserialize(c, Cart.class);
                }
            }
        }

        List<CartItem> cartItems = cart.getItems();
        List<Product> products = new ArrayList<>();
        double total = 0.0;

        for (CartItem item : cartItems) {
            Product product = productService.getProductById(item.getProductId());
            if (product != null) {
                item.updateTotalPrice(product.getDiscountedPrice());
                total += item.getTotalPrice();
                products.add(product);
            }
        }

       
        model.addAttribute("cartItems", cartItems);   // quantities and totalPrice
        model.addAttribute("products", products);     // product info like name, img, rating
        model.addAttribute("totalAmount", total);     // total cart price
        model.addAttribute("css", "cart");

        return "cart";
    }

    @PostMapping("/remove")
    public String removeFromCart(@RequestParam Long productId, HttpServletRequest request, HttpServletResponse response) throws Exception {
        Cart cart = getCartFromCookie(request);
        cart.getItems().removeIf(item -> item.getProductId().equals(productId));
        saveCartToCookie(cart, response);
        return "redirect:/cart";
    }

    @PostMapping("/update")
    public String updateCartItem(@RequestParam Long productId,
                                 @RequestParam int quantity,
                                 HttpServletRequest request,
                                 HttpServletResponse response) throws Exception {
        Cart cart = getCartFromCookie(request);
        for (CartItem item : cart.getItems()) {
            if (item.getProductId().equals(productId)) {
                item.setQuantity(quantity);
                Product product = productService.getProductById(productId);
                item.updateTotalPrice(product.getDiscountedPrice());
                break;
            }
        }
        saveCartToCookie(cart, response);
        return "redirect:/cart";
    }


}
