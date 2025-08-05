package com.sam.flipcart.entities;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.List;

@Entity
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long orderId;

    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "userId", nullable = false)
   private User user  ;
   
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "addressId", nullable = false)
    private Address address  ;
    private double totalAmount;

    private String paymentMode;
    private String status; // e.g., "PLACED"

    public String getCancelReason() {
		return cancelReason;
	}

	public void setCancelReason(String cancelReason) {
		this.cancelReason = cancelReason;
	}

	private Timestamp orderDate;
    
    @Column(name="deliveryDate",nullable = true)
    private Timestamp deliveryDate;
    @Column(name="shippedDate",nullable = true)
    private Timestamp shippedDate;

    private BigDecimal deliveryFee;

    @Column(nullable = true)
    private String cancelReason;
    public Timestamp getShippedDate() {
		return shippedDate;
	}

	public void setShippedDate(Timestamp shippedDate) {
		this.shippedDate = shippedDate;
	}

	



	public Timestamp getDeliveryDate() {
		return deliveryDate;
	}

	
	public void setDeliveryDate(Timestamp deliveryDate) {
		this.deliveryDate = deliveryDate;
	}

	@OneToMany(mappedBy = "order", cascade = CascadeType.ALL)
    private List<OrderItem> items;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "deliveryAgent_id", nullable = true)
    private User deliveryAgent;


	public User getDeleiveryAgent() {
		return deliveryAgent;
	}

	public void setDeleiveryAgent(User deleiveryAgent) {
		this.deliveryAgent = deleiveryAgent;
	}

	public Long getOrderId() {
		return orderId;
	}

	public void setOrderId(Long orderId) {
		this.orderId = orderId;
	}



	public User getUser() {
		return user;
	}

	public void setUser(User user) {
		this.user = user;
	}

	public User getDeliveryAgent() {
		return deliveryAgent;
	}

	public void setDeliveryAgent(User deliveryAgent) {
		this.deliveryAgent = deliveryAgent;
	}

	

	public Address getAddress() {
		return address;
	}

	public void setAddress(Address address) {
		this.address = address;
	}

	public double getTotalAmount() {
		return totalAmount;
	}

	public void setTotalAmount(double totalAmount) {
		this.totalAmount = totalAmount;
	}

	public String getPaymentMode() {
		return paymentMode;
	}

	public void setPaymentMode(String paymentMode) {
		this.paymentMode = paymentMode;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public Timestamp getOrderDate() {
		return orderDate;
	}

	public void setOrderDate(Timestamp orderDate) {
		this.orderDate = orderDate;
	}

	public List<OrderItem> getItems() {
		return items;
	}

	public void setItems(List<OrderItem> items) {
		this.items = items;
	}

	

	
	
	

	
	
	public Order(Long orderId, User user, Address address, double totalAmount, String paymentMode, String status,
			Timestamp orderDate, Timestamp deliveryDate, Timestamp shippedDate, BigDecimal deliveryFee,
			String cancelReason, List<OrderItem> items, User deliveryAgent) {
		super();
		this.orderId = orderId;
		this.user = user;
		this.address = address;
		this.totalAmount = totalAmount;
		this.paymentMode = paymentMode;
		this.status = status;
		this.orderDate = orderDate;
		this.deliveryDate = deliveryDate;
		this.shippedDate = shippedDate;
		this.deliveryFee = deliveryFee;
		this.cancelReason = cancelReason;
		this.items = items;
		this.deliveryAgent = deliveryAgent;
	}

	public BigDecimal getDeliveryFee() {
		return deliveryFee;
	}

	public void setDeliveryFee(BigDecimal deliveryFee) {
		this.deliveryFee = deliveryFee;
	}

	public Order() {
		super();
		// TODO Auto-generated constructor stub
	}

    // Getters and Setters
}
