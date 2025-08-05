package com.sam.flipcart.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.sam.flipcart.entities.Address;
import com.sam.flipcart.entities.Notification;
import com.sam.flipcart.entities.Order;
import com.sam.flipcart.entities.User;
import com.sam.flipcart.services.AddressService;
import com.sam.flipcart.services.NotificationService;
import com.sam.flipcart.services.OrderService;
import com.sam.flipcart.services.UserService;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

@Controller
@RequestMapping("/profile")
public class ProfileController {

	@Autowired
	private UserService userService;
	
	@Autowired
	private AddressService addressService;
	
	@Autowired
	private OrderService orderService;
	
	@Autowired
	private NotificationService notificationService;
	
	@GetMapping("/personal")
	public String showPersonalInfo(@RequestParam(value = "edit", required = false) Boolean edit, HttpSession session,Model model) {
	    model.addAttribute("section", "personal-info");
	    model.addAttribute("edit", edit != null && edit);
	    model.addAttribute("css","profile");
	    return "profile";
	}
	
	  @PostMapping("/updateNameGender")
	    public String updateNameGender(@RequestParam("firstname") String firstname,
	                                   @RequestParam("lastname") String lastname,
	                                   @RequestParam("gender") String gender,
	                                   HttpSession session) {

	        User currentUser = (User) session.getAttribute("user");
	        if (currentUser != null) {
	            currentUser.setFirstname(firstname);
	            currentUser.setLastName(lastname);
	            currentUser.setGender(gender);

	            userService.updateUser(currentUser);
	            session.setAttribute("user", currentUser);
	        }

	        return "redirect:/profile/personal";
	    }

	    // ✅ Update Email
	    @PostMapping("/updateEmail")
	    public String updateEmail(@RequestParam("emailAdress") String email,
	                              HttpSession session) {

	        User currentUser = (User) session.getAttribute("user");
	        if (currentUser != null) {
	            currentUser.setEmailAdress(email);
	            userService.updateUser(currentUser);
	            session.setAttribute("user", currentUser);
	        }

	        return "redirect:/profile/personal";
	    }

	    // ✅ Update Mobile
	    @PostMapping("/updateMobile")
	    public String updateMobile(@RequestParam("mobileNumber") String mobile,
	                               HttpSession session) {

	        User currentUser = (User) session.getAttribute("user");
	        if (currentUser != null) {
	            currentUser.setMobileNumber(mobile);
	            userService.updateUser(currentUser);
	            session.setAttribute("user", currentUser);
	        }

	        return "redirect:/profile/personal";
	    }

	    
	    @GetMapping("/address")
	    public String showAddresses(Model model, HttpSession session) {
	        User user = (User) session.getAttribute("user");
	        List<Address> addresses = addressService.getAddressesByUserId(user.getId());
	        model.addAttribute("addresses", addresses);
	        model.addAttribute("address", new Address()); 
	        model.addAttribute("section", "address");
	        model.addAttribute("css", "profile");
	        return "profile"; 
	    }
	    
	    @PostMapping("/address/add")
	    public String addAddress(@Valid @ModelAttribute Address address,
	                             BindingResult result,
	                             Model model,
	                             HttpSession session) {

	        if (result.hasErrors()) {
	            // If validation fails, re-fetch saved addresses for display
	            User user = (User) session.getAttribute("user");
	            List<Address> addresses = addressService.getAddressesByUserId(user.getId());
	            model.addAttribute("addresses", addresses);
	            model.addAttribute("css", "profile");
	            model.addAttribute("showAddressForm", true);
	            model.addAttribute("section", "address");
	            return "profile"; // Stay on profile page with address fragment and show errors
	        }

	        User user = (User) session.getAttribute("user");
	        address.setUser(user);
	        addressService.save(address);
	        return "redirect:/profile/address";
	    }
	    
	    
	    @GetMapping("/orders")
	    public String showUserOrders(Model model, HttpSession session) {
	        User user = (User) session.getAttribute("user");
	        if (user == null) {
	            return "redirect:/login";
	        }

	        List<Order> orders = orderService.getAllOrderByUserid(user.getId());
	        model.addAttribute("orders", orders);
	        model.addAttribute("section", "orders");
	        model.addAttribute("css", "profile");
	        return "profile";
	    }
	    
	    @GetMapping("/notifications")
	    public String showNotifications(HttpSession session, Model model) {
	        User user = (User) session.getAttribute("user");

	        if (user == null) {
	            return "redirect:/login"; // or error page
	        }

	        List<Notification> notifications = notificationService.getUserNotifications(user.getId());
	        model.addAttribute("notifications", notifications);
	        model.addAttribute("section", "notification");
	        model.addAttribute("css", "profile");
	        return "profile";
	    }
	    
	    
	    @PostMapping("/address/delete/{id}")
	    @ResponseBody
	    public ResponseEntity<String> deleteAddress(@PathVariable("id") int id) {
	        try {
	            addressService.deleteAddressById(id);
	            return ResponseEntity.ok("Address deleted successfully");
	        } catch (RuntimeException e) {
	            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
	        } catch (Exception e) {
	            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Failed to delete address");
	        }
	    }


}
