package com.sam.flipcart.services;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Timestamp;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sam.flipcart.dao.AddressRepository;
import com.sam.flipcart.dao.NotificationRepository;
import com.sam.flipcart.dao.OrderItemRepository;
import com.sam.flipcart.dao.OrderRepository;
import com.sam.flipcart.dao.ProductVariantRepository;
import com.sam.flipcart.dao.UserRepository;
import com.sam.flipcart.entities.Address;
import com.sam.flipcart.entities.Notification;
import com.sam.flipcart.entities.Order;
import com.sam.flipcart.entities.OrderItem;
import com.sam.flipcart.entities.User;
import com.sam.flipcart.entities.Variant;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private ProductVariantRepository variantRepository;
    
    @Autowired
    private NotificationRepository notificationRepository;
    
    @Autowired
    private AddressRepository addressRepository;
    
    @Autowired
    private UserRepository userRepository;

    public void saveOrder(int variantId, int addressId, double amount, BigDecimal deliveryFee, String paymentMode, int userId) {
        // Fetch the Variant
        Variant variant = variantRepository.findById((long)variantId).orElse(null);
        if (variant == null) {
            throw new RuntimeException("Variant not found with ID: " + variantId);
        }

        User user = userRepository.getById(userId);
        Address address = addressRepository.findById(addressId).orElseThrow();
        // Create the order
        Order order = new Order();
        order.setUser(user);
        order.setAddress(address);
        order.setTotalAmount(amount);
        order.setPaymentMode(paymentMode);
        order.setDeliveryFee(deliveryFee);
        order.setStatus("PLACED");
        order.setOrderDate(new Timestamp(System.currentTimeMillis()));

        // Create the order item
        OrderItem item = new OrderItem();
        item.setVariant(variant); // ✅ Set Variant
        item.setQuantity(1);
        item.setPrice(amount);
        item.setOrder(order);     // Set foreign key

        // Attach item to order
        order.setItems(Collections.singletonList(item));

      
        // Save order (will cascade to order items)
        orderRepository.save(order);
    }

    public List<Order> getAllOrderByUserid(int userId) {
        return orderRepository.findByUserId(userId);
    }
    
    public Order getOrderById(Long orderId) {
        Optional<Order> optionalOrder = orderRepository.findById(orderId);
        return optionalOrder.orElseThrow(() -> 
            new RuntimeException("Order not found with ID: " + orderId));
    }

	public Long countAll() {
		// TODO Auto-generated method stub
		return orderItemRepository.count();
	}
	
	public void changeAddress(Order order)
	{
		
		orderRepository.save(order);
	}

	public void updateOrderStatus(Order order) {

		    // Create notification message
		 if(order.getStatus().equals("SHIPPED"))
		 {
			  User deliveryAgent = assignDeliveryToAgent(order.getAddress().getId());
		        order.setDeleiveryAgent(deliveryAgent);
		        order.setShippedDate(new Timestamp(System.currentTimeMillis()));
		 }
		 if(order.getStatus().equals("DELIVERED"))
		 {
			 order.setDeliveryDate(new Timestamp(System.currentTimeMillis()));
		 }
		    String message = "Your order #" + order.getOrderId() + " status has been updated to '" + order.getStatus() + "'.";

		   
		    // Create and save notification
		    Notification notification = new Notification();
		    notification.setUserId(order.getUser().getId()); // Assuming order has getUserId()
		    notification.setMessage(message);
		    notification.setRedirectUrl("/order_details?orderId=" + order.getOrderId());
		    notification.setUnread(true);
		    

		    notificationRepository.save(notification);
		    orderRepository.save(order);
		
	}
	public void cancelOrderById(Long orderId) {
		Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
	            order.setStatus("CANCELLED");
	            orderRepository.save(order);
	}

	
	
	
	
	
	
public User assignDeliveryToAgent(int addressId) {
    Address deliveryAddress = addressRepository.findById(addressId).orElse(null);
    if (deliveryAddress == null) {
        throw new RuntimeException("Address not found with ID: " + addressId);
    }

    int deliveryPincode = deliveryAddress.getPincode();
    String[] deliveryLatLon = ORSDistanceExample.getLatLongFromPostalCode(String.valueOf(deliveryPincode));
    if (deliveryLatLon[0] == null || deliveryLatLon[1] == null) {
        throw new RuntimeException("Failed to fetch lat/lon for delivery address.");
    }

    // Fetch all available agents
    List<User> availableAgents = userRepository.findByRoleAndIsAvailable("ROLE_AGENT", true);

    double minDistance = Double.MAX_VALUE;
    User nearestAgent = null;

    for (User agent : availableAgents) {
      List<Address> agentAddress = agent.getAdresses(); // Assuming one address per agent
        if (agentAddress == null || agentAddress.isEmpty()) continue;

        
        String agentPincode = String.valueOf(agentAddress.get(0).getPincode());
        String[] agentLatLon = ORSDistanceExample.getLatLongFromPostalCode(agentPincode);

        if (agentLatLon[0] == null || agentLatLon[1] == null) continue;

        try {
            double distance = ORSDistanceExample.countDistance(
                deliveryLatLon[1], agentLatLon[1],
                deliveryLatLon[0], agentLatLon[0]
            );

            if (distance < minDistance) {
                minDistance = distance;
                nearestAgent = agent;
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    return nearestAgent;
}

public List<Order> getOrdersAssignedToAgent(User agent) {
    return orderRepository.findByDeliveryAgent(agent);
}
public List<Order> getDeliveredOrdersByAgent(User agent) {
    return orderRepository.findByDeliveryAgentAndStatusOrderByOrderDateDesc(agent, "DELIVERED");
}

public int countTodayOrders(User agent) {
	
	return orderRepository.countTodayOrders(agent.getId());
}

public int countPendingOrders(User agent) {
	
	return orderRepository.countByDeliveryAgentAndStatus(agent,"SHIPPED");
}

public int countDeliveredOrders(User agent) {
	
	return orderRepository.countByDeliveryAgentAndStatus(agent, "DELIVERED");
}
public BigDecimal calculateDeliveryFee(double distance) {
    BigDecimal baseFee = new BigDecimal("20.00");
    BigDecimal perKmFee = new BigDecimal("5.00");
    BigDecimal distanceBD = BigDecimal.valueOf(distance);

    BigDecimal twoKm = new BigDecimal("2.00");

    if (distanceBD.compareTo(twoKm) <= 0) {
        return baseFee.setScale(2, RoundingMode.HALF_UP);
    } else {
        BigDecimal extraDistance = distanceBD.subtract(twoKm);
        BigDecimal extraFee = extraDistance.multiply(perKmFee);
        return baseFee.add(extraFee).setScale(2, RoundingMode.HALF_UP);
    }
}
	

}
