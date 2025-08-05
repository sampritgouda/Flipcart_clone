package com.sam.flipcart.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.sam.flipcart.dao.OrderRepository;
import com.sam.flipcart.entities.Address;
import com.sam.flipcart.entities.Order;
import com.sam.flipcart.services.AddressService;
import com.sam.flipcart.services.OrderService;

@Controller
public class OrderController {

	@Autowired
	private OrderService orderService;
	
	@Autowired
	private AddressService addressService;
	
	@Autowired
	private OrderRepository orderRepository;
	
	@GetMapping("/order_details")
	public String showOrderDetails(@RequestParam("orderId") Long orderId, Model model) {
	    Order order = orderService.getOrderById(orderId);
	    List<Address> all_address = addressService.getAddressesByUserId(order.getUser().getId());
	    Address address = order.getAddress();
	    model.addAttribute("order", order);
	    model.addAttribute("address", address);
	    model.addAttribute("alladdress", all_address);
	    model.addAttribute("css","order_details");
	    return "order_details";
	}
	
	 @PostMapping("/order/cancel/{id}")
	    public ResponseEntity<String> cancelOrder(@PathVariable Long id) {
	        try {
	            orderService.cancelOrderById(id);
	            
	                return ResponseEntity.ok("Order cancelled successfully.");
	           
	            
	        } 
	        catch (RuntimeException e) {
				
	        	return ResponseEntity.status(400).body("Failed to cancel order.");
			}
	        catch (Exception e) {
	            return ResponseEntity.status(500).body("Server error while cancelling order.");
	        }
	    }
	 
	 @PostMapping("/change-address/order")
	    @ResponseBody
	    public ResponseEntity<String> changeOrderAddress(@RequestParam("addressId") int addressId,
	                                     @RequestParam("orderId") Long orderId) {

		 try
		 {
	       Order order = orderRepository.findById(orderId).orElseThrow();
	       Address newaddress = addressService.getAddressById(addressId);
	       order.setAddress(newaddress);
	       orderService.changeAddress(order);
	       return ResponseEntity.ok("Address Cahnaged Successfully!");
		 }
		 catch (Exception e) {
			return ResponseEntity.status(400).body("Failed to change Address!");
		}

	        
	    }}
