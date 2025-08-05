package com.sam.flipcart.dao;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.sam.flipcart.entities.Address;
import com.sam.flipcart.entities.User;

public interface AddressRepository extends JpaRepository<Address, Integer> {

	List<Address> findByUserId(int userId);

	Address findByUser(User admin);
}
