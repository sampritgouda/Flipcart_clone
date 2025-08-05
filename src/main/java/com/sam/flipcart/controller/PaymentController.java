package com.sam.flipcart.controller;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.sam.flipcart.entities.Order;
import com.sam.flipcart.entities.RazorpayPaymentRequest;
import com.sam.flipcart.entities.User;
import com.sam.flipcart.services.OrderService;

import jakarta.servlet.http.HttpSession;

import java.util.HashMap;
import java.util.Map;

@RestController
public class PaymentController {

    @Autowired
    private OrderService orderService;

    @PostMapping("/razorpay-payment")
    public Map<String, String> handleRazorpayPayment(@RequestBody RazorpayPaymentRequest request,HttpSession session) {
        Map<String, String> response = new HashMap<>();

        try {
        	 User user =(User) session.getAttribute("user");
        	 int userId = user.getId();
             orderService.saveOrder(
                     request.getProductId(),
                     request.getAddressId(),
                     request.getAmount(),
                     request.getDeliveryFee(),
                     "RAZORPAY",
                     userId);

            response.put("status", "success");
        } catch (Exception e) {
            e.printStackTrace();
            response.put("status", "failure");
        }
        return response;
    }
    @PostMapping("/cashondelivery-payment")
    public Map<String, String> handlecashOnDeliveryPayment(@RequestBody RazorpayPaymentRequest request,HttpSession session) {
    	Map<String, String> response = new HashMap<>();
    	
    	try {
    		User user =(User) session.getAttribute("user");
    		int userId = user.getId();
    		orderService.saveOrder(
    				request.getProductId(),
    				request.getAddressId(),
    				request.getAmount(),
    				request.getDeliveryFee(),
    				"CASH ON DELIVERY",
    				userId);
    		
    		response.put("status", "success");
    	} catch (Exception e) {
    		e.printStackTrace();
    		response.put("status", "failure");
    	}
    	
    	return response;
    }
}
