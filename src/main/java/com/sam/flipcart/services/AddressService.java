package com.sam.flipcart.services;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sam.flipcart.dao.AddressRepository;
import com.sam.flipcart.dao.OrderRepository;
import com.sam.flipcart.entities.Address;
import com.sam.flipcart.entities.Order;


@Service
public class AddressService {
	@Autowired
	private AddressRepository addressRepository;
	
	@Autowired
	private OrderRepository orderRepository;

	public List<Address> getAddressesByUserId(int userId)
	{
		return addressRepository.findByUserId(userId);
	}
	public Address save(Address address)
	{
		
    return addressRepository.save(address);
	}
	
	public Address getAddressById(int id)
	{
		Optional<Address> address = addressRepository.findById(id);
		return address.orElseThrow(() -> 
        new RuntimeException("Order not found with ID: " + id));

	}
	public void deleteAddressById(int id) {
	    Address address = addressRepository.findById(id)
	        .orElseThrow(() -> new RuntimeException("Address not found"));

	    boolean hasPendingOrders = orderRepository.existsByAddressIdAndStatusNot(id, "DELIVERED");

	    if (hasPendingOrders) {
	        throw new RuntimeException("Cannot delete address. It is linked to an undelivered order.");
	    }

	    addressRepository.deleteById(id);
	}

}
