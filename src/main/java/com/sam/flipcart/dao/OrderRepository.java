package com.sam.flipcart.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.sam.flipcart.entities.Address;
import com.sam.flipcart.entities.Order;
import com.sam.flipcart.entities.User;

import java.math.BigDecimal;
import java.util.List;


@Repository
public interface OrderRepository extends JpaRepository<Order, Long>{

  List<Order> findByUserId(int userId);

  boolean existsByAddressIdAndStatusNot(int addressId, String status);

List<Order> findByDeliveryAgent(User agent);

List<Order> findByDeliveryAgentAndStatusOrderByOrderDateDesc(User deliveryAgent, String status);

@Query("SELECT COUNT(o) FROM Order o WHERE o.deliveryAgent.id = :agentId AND DATE(o.shippedDate) = CURRENT_DATE")
int countTodayOrders(@Param("agentId") int agentId);

int countByDeliveryAgentAndStatus(User agent, String status);

@Query("SELECT COALESCE(SUM(o.deliveryFee), 0) FROM Order o WHERE o.deliveryAgent.id = :agentId AND o.status = 'DELIVERED'")
BigDecimal getTotalEarnings(@Param("agentId") int agentId);

@Query("SELECT COALESCE(SUM(o.deliveryFee), 0) FROM Order o WHERE o.deliveryAgent.id = :agentId AND o.status = 'DELIVERED' AND DATE(o.deliveryDate) = CURRENT_DATE")
BigDecimal getTodayEarnings(@Param("agentId") int agentId);

    @Modifying
    @Transactional
    @Query("UPDATE Order o SET o.address.id = :addressId WHERE o.orderId = :orderId")
    void updateOrderAddress(@Param("orderId") Long orderId, @Param("addressId") int addressId);




}
