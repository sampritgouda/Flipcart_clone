package com.sam.flipcart.controller;

import java.util.List;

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
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.sam.flipcart.entities.User;
import com.sam.flipcart.services.OrderService;
import com.sam.flipcart.services.ProductService;
import com.sam.flipcart.services.UserService;

@Controller
@RequestMapping("/admin")
public class AdminController {
	  @Autowired private UserService userService;
	    @Autowired private ProductService productService;
	    @Autowired private OrderService orderService;

	    @GetMapping("/dashboard")
	    public String showDashboard(Model model) {
	        model.addAttribute("totalUsers", userService.countAll());
	        model.addAttribute("totalProducts", productService.countAll());
	        model.addAttribute("totalOrders", orderService.countAll());
	        model.addAttribute("css", "dashboard");
	        
	        return "admin/dashboard";
	    }
	    
	    @GetMapping("/users")
	    public String getAllUsers(Model model) {
	        List<User> users = userService.findAll(); // Or use service
	        model.addAttribute("usersList", users);
	        model.addAttribute("css", "users");
	        return "admin/users"; // maps to users.html
	    }

	    @PostMapping("/user/toggle/{id}")
	    public String toggleUserStatus(@PathVariable int id) {
	        User user = userService.findById(id);
	        user.setEnabled(!user.isEnabled());
	        userService.saveUser(user);
	        return "redirect:/admin/users";
	    }
	    
	    @GetMapping("/user/edit/{id}")
	    public String editUser(@PathVariable int id, Model model) {
	        User user = userService.findById(id);
	        model.addAttribute("user", user);
	        model.addAttribute("css", "edit-user");
	        return "admin/edit-user"; // you will create this page
	    }

	    @PostMapping("/user/update")
	    public String updateUser(@ModelAttribute("user") User user) {
	        userService.saveUser(user);
	        return "redirect:/admin/users";
	    }
	    
	    @PostMapping("/user/delete/{id}")
	    @ResponseBody
	    public ResponseEntity<String> deleteUser(@PathVariable("id") int id) {
	        System.out.println("Deleting user with ID: " + id);
	        try {
	            User user = userService.findById(id);
	            if (user == null) {
	                return ResponseEntity.status(HttpStatus.NOT_FOUND)
	                                     .body("User not found.");
	            }
	            userService.deleteUser(user);
	            return ResponseEntity.ok("User deleted successfully.");
	        } catch (Exception e) {
	            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
	                                 .body("Failed to delete user.");
	        }
	    }



	    @GetMapping("/user/add")
	    public String showAddUserForm(Model model) {
	        model.addAttribute("user", new User());
	        model.addAttribute("css","add-user");
	        return "admin/add-user";
	    }

	    @PostMapping("/user/add")
	    public ResponseEntity<?> processAddUser(@RequestBody User user) {
	        try {
	            userService.addUser(user);
	            return ResponseEntity.ok().build(); // HTTP 200
	        } catch (Exception e) {
	            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
	                                 .body("Failed to add user. Please try again.");
	        }
	    }



}
