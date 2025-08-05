package com.sam.flipcart.controller;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import com.sam.flipcart.dao.AddressRepository;
import com.sam.flipcart.dao.ProductVariantRepository;
import com.sam.flipcart.dao.UserRepository;
import com.sam.flipcart.entities.Address;
import com.sam.flipcart.entities.Product;
import com.sam.flipcart.entities.User;
import com.sam.flipcart.entities.Variant;
import com.sam.flipcart.services.*;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

@Controller
public class CheckoutController {

    private final OrderService orderService;

    private final AddressRepository addressRepository;

    private final UserRepository userRepository;

    private final UserService userService;

	@Autowired
	private ProductService productService;
	
	@Autowired
	private ProductVariantRepository productVariantRepository;
	
	@Autowired
	private AddressService addressService;

    CheckoutController(UserService userService, UserRepository userRepository, AddressRepository addressRepository, OrderService orderService) {
        this.userService = userService;
        this.userRepository = userRepository;
        this.addressRepository = addressRepository;
        this.orderService = orderService;
    }
	
	@GetMapping("/checkout/{variantId}")
	public String checkoutPage(@PathVariable Long variantId, HttpSession session, Model model) {
	    User user = (User) session.getAttribute("user");

	    Variant variant = productVariantRepository.findById(variantId).orElse(null);
	    if (variant == null) {
	        return "redirect:/error"; // or handle gracefully
	    }

	    Product product = variant.getProduct();
	    List<Address> addresses = addressService.getAddressesByUserId(user.getId());

	    model.addAttribute("product", product);
	    model.addAttribute("variant", variant); // so price/stock can reflect variant
	    model.addAttribute("address", new Address());
	    model.addAttribute("addresses", addresses);
	    model.addAttribute("css", "checkout");
	    return "checkout";
	}

	
	@PostMapping("/add/place-order")
	public String addAndPlaceOrder(@RequestParam("productId") Long productId,
	                               @Valid @ModelAttribute Address address,
	                               BindingResult result,
	                               Model model,
	                               HttpSession session) {
	    User user = (User) session.getAttribute("user");

	    if (user == null) {
	        return "redirect:/login";
	    }

	    Product product = productService.getProductById(productId);
	    if (result.hasErrors()) {
	        List<Address> addresses = addressService.getAddressesByUserId(user.getId());

	        model.addAttribute("addresses", addresses);
	        model.addAttribute("product", product);
	        model.addAttribute("variant", product.getVariants().get(0)); // Optional: Adjust this
	        model.addAttribute("css", "checkout");
	        model.addAttribute("showAddressForm", true);
	        return "checkout";
	    }

	    // Save address
	    address.setUser(user);
	    Address savedAddress = addressService.save(address);

	    return "redirect:/place-order?addressId=" + savedAddress.getId() + "&productId=" + productId;
	}

	
	@GetMapping("/place-order")
	public String placeOrder(@RequestParam("addressId") int addressId,
	                         @RequestParam("productId") int productId,
	                         Model model) {
		Address address = addressService.getAddressById(addressId);
		String[] lang1 = ORSDistanceExample.getLatLongFromPostalCode(String.valueOf(address.getPincode()));
		User admin = userRepository.findByRole("ROLE_ADMIN");
		Address adminaddress = addressRepository.findByUser(admin);
		String[] lang2 = ORSDistanceExample.getLatLongFromPostalCode(String.valueOf(adminaddress.getPincode()));
		double distance;
		try {
			distance = ORSDistanceExample.countDistance(lang1[1], lang2[1], lang1[0], lang2[0]);
			BigDecimal deliveryFee = orderService.calculateDeliveryFee(distance);
			model.addAttribute("deliveryFee",deliveryFee);
			System.out.println(deliveryFee);
		} catch (IOException e) {
			
			e.printStackTrace();
		}
	    Product product = productService.getProductById(productId);
	    model.addAttribute("product", product);
	    model.addAttribute("addressId", addressId);
	    model.addAttribute("css", "payment");
	    return "payment"; // payment.html
	}


}
