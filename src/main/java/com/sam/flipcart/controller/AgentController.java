package com.sam.flipcart.controller;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.sam.flipcart.dao.OrderRepository;
import com.sam.flipcart.dao.UserRepository;
import com.sam.flipcart.entities.Order;
import com.sam.flipcart.entities.User;
import com.sam.flipcart.services.EmailService;
import com.sam.flipcart.services.OrderService;
import com.sam.flipcart.services.ProductService;
import com.sam.flipcart.services.UserService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/agent")
public class AgentController {

    private final UserRepository userRepository;

	 @Autowired private UserService userService;
	    @Autowired private ProductService productService;
	    @Autowired private OrderService orderService;
	    
	    @Autowired
	    private EmailService emailService;
	    
	    @Autowired
	    private OrderRepository orderRepository;

    AgentController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping("/dashboard")
    public String agentDashboard(HttpSession session, Model model) {
        User agent = (User) session.getAttribute("user");
        

        int todayOrders = orderService.countTodayOrders(agent);
        int pendingOrders = orderService.countPendingOrders(agent);
        int deliveredOrders = orderService.countDeliveredOrders(agent);
        BigDecimal totalEarnings = orderRepository.getTotalEarnings(agent.getId());
        BigDecimal todayEarnings = orderRepository.getTodayEarnings(agent.getId());

        model.addAttribute("todayOrders", todayOrders);
        model.addAttribute("pendingOrders", pendingOrders);
        model.addAttribute("deliveredOrders", deliveredOrders);
        model.addAttribute("totalEarnings", totalEarnings);
        model.addAttribute("todayEarnings", todayEarnings);
        model.addAttribute("css", "dashboard");

        return "agent/dashboard";
    }
	    
	    @GetMapping("/assigned-orders")
	    public String assignedOrders(Model model, HttpSession session) {
	        User agent =(User) session.getAttribute("user");
	        List<Order> assignedOrders = orderService.getOrdersAssignedToAgent(agent);
	        assignedOrders.forEach(o->System.out.println(o.getUser().getFirstname()));
	        model.addAttribute("assignedOrders", assignedOrders);
	        model.addAttribute("css", "assigned-orders"); // for loading assigned-orders.css
	        return "agent/assigned-orders";
	    }
	    
	    @GetMapping("/history")
	    public String deliveryHistory(Model model, HttpSession session) {
	        User agent = (User)session.getAttribute("user");
	        List<Order> deliveredOrders = orderService.getDeliveredOrdersByAgent(agent);
	        model.addAttribute("deliveredOrders", deliveredOrders);
	        model.addAttribute("css", "deliveryhistory"); // loads deliveryhistory.css
	        return "agent/deliveryhistory";
	    }
	    
	    
	    @PostMapping("/send-otp/{orderId}")
	    public ResponseEntity<String> sendOtp(@PathVariable Long orderId,HttpSession session,@RequestBody Map<String,String> request) {
	        try {
	            Order order = orderService.getOrderById(orderId);
	            String email = order.getUser().getEmailAdress();
	            String option = request.get("option");
	            int otp = emailService.sendDeliveryotp(email,option);  
	            
	            session.setAttribute("deliveryotp", String.valueOf(otp));
	            return ResponseEntity.ok("OTP sent successfully");
	        } catch (Exception e) {
	            return ResponseEntity.status(500).body("Failed to send OTP: " + e.getMessage());
	        }
	    }

	    
	    @PostMapping("/delivery-order")
	    public ResponseEntity<String> verifyOtp(@RequestBody Map<String, String> request,HttpSession session) {
	        try {
	        	
	            Long orderId = Long.parseLong(request.get("orderId"));
	            
	            String enteredOtp = request.get("otp");
	            String option = request.get("option");
	            System.out.println(enteredOtp);
	          
	           String otp = (String)session.getAttribute("deliveryotp");
	          
	            boolean isValid = otp.equals(enteredOtp);
	       

	            if (isValid) {
	            	System.out.println("correct input");
	            	Order order = orderService.getOrderById(orderId);
	            	if(option.equals("DELIVER"))
	            	{
	            	order.setStatus("DELIVERED");
	            	}
	            	else
	            	{
	            		order.setStatus("CANCELLED");
	            	}
	                orderService.updateOrderStatus(order);
	                return ResponseEntity.ok("success");
	            } else {
	                return ResponseEntity.status(400).body("Invalid OTP");
	            }

	        } catch (NumberFormatException e) {
	            return ResponseEntity.badRequest().body("Invalid input");
	        } catch (Exception e) {
	            return ResponseEntity.status(500).body("Error verifying OTP: " + e.getMessage());
	        }
	    }

	    
	    
	    @PostMapping("/cancel-order")
	    public ResponseEntity<String> cancelOrderWithOtp(@RequestBody Map<String, String> request, HttpSession session) {
	        try {
	            Long orderId = Long.parseLong(request.get("orderId"));
	            String enteredOtp = request.get("otp");
	            String cancelReason = request.get("cancelReason");

	            String sessionOtp = (String) session.getAttribute("deliveryotp");

	            if (sessionOtp == null || !sessionOtp.equals(enteredOtp)) {
	                return ResponseEntity.status(400).body("Invalid OTP");
	            }

	            // Fetch and update the order
	            Order order = orderService.getOrderById(orderId);
	            order.setStatus("CANCELLED");
	            order.setCancelReason(cancelReason);  // make sure this field exists in the Order entity
	            orderService.updateOrderStatus(order);

	            return ResponseEntity.ok("success");

	        } catch (NumberFormatException e) {
	            return ResponseEntity.badRequest().body("Invalid input");
	        } catch (Exception e) {
	            return ResponseEntity.status(500).body("Error cancelling order: " + e.getMessage());
	        }
	    }

	    
	    @PostMapping("/update-status")
	    @ResponseBody
	    public String updateUserStatus(@RequestParam String status, HttpSession session) {
	    	System.out.println(status);
	        User user = (User) session.getAttribute("user"); // Assuming logged in user id in session
	        boolean isAvailable = "online".equals(status);
	        userRepository.updateIsAvailable(user.getId(), isAvailable);
	        user.setAvailable(isAvailable);
	        session.setAttribute("user", user);
	        return "success";
	    }


}
