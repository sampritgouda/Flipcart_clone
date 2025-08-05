package com.sam.flipcart.dao;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.sam.flipcart.entities.OrderItem;
import com.sam.flipcart.entities.User;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem , Long> {

	
	    List<OrderItem> findByOrderOrderId(Long orderId);

		
	

}
