package com.sam.flipcart.controller;


import com.sam.flipcart.dao.AddressRepository;
import com.sam.flipcart.dao.OrderItemRepository;
import com.sam.flipcart.dao.OrderRepository;
import com.sam.flipcart.entities.Address;
import com.sam.flipcart.entities.Order;
import com.sam.flipcart.entities.OrderItem;
import com.sam.flipcart.services.OrderService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/admin/order")
public class AdminOrderController {

    @Autowired
    private OrderRepository orderRepository;
    
    @Autowired
    private OrderService orderService;
    
    @Autowired
    private OrderItemRepository orderItemRepository;

    
    @Autowired
    private AddressRepository addressRepository;
    // Show all orders
    @GetMapping("/all")
    public String viewAllOrders(Model model) {
        List<Order> orders = orderRepository.findAll();
        model.addAttribute("orders", orders);
        model.addAttribute("css", "admin-order");
        return "admin/admin-order";
    }

    // Cancel an order
    @GetMapping("/cancel/{orderId}")
    public String cancelOrder(@PathVariable Long orderId) {
        orderRepository.findById(orderId).ifPresent(order -> {
            order.setStatus("CANCELLED");
            orderService.updateOrderStatus(order);
        });
        return "redirect:/admin/order/all";
    }

    // Update status
    @PostMapping("/update-status/{orderId}")
    @ResponseBody
    public ResponseEntity<String> updateStatusViaAjax(@PathVariable Long orderId,
                                                      @RequestBody Map<String, String> json) {
        try {
            String newStatus = json.get("status");

            orderRepository.findById(orderId).ifPresent(order -> {
                order.setStatus(newStatus.toUpperCase());
                orderService.updateOrderStatus(order);
            });

            return ResponseEntity.ok("Status updated");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                                 .body("Failed to update status: " + e.getMessage());
        }
    }


    @GetMapping("/view/{orderId}")
    public String viewOrder(@PathVariable Long orderId, Model model) {
        Order order = orderService.getOrderById(orderId);
        Address address = order.getAddress();
        
        List<OrderItem> orderItems = orderItemRepository.findByOrderOrderId(orderId);

        model.addAttribute("order", order);
        model.addAttribute("address", address);
        model.addAttribute("orderItems", orderItems);
        model.addAttribute("css", "order-view");
        return "admin/order-view";
    }

}
