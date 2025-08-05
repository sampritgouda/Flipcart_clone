package com.sam.flipcart.dao;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import com.sam.flipcart.entities.User;

public interface UserRepository extends JpaRepository<User, Integer> {

	 User findByEmailAdress(String email);
	
	 List<User> findByRoleAndIsAvailable(String role, boolean isAvailable);

	User findByRole(String string);

	@Modifying
	@Transactional
	@Query("UPDATE User u SET u.isAvailable = :isAvailable WHERE u.id = :userId")
	void updateIsAvailable(@Param("userId") int userId, @Param("isAvailable") boolean isAvailable);

	
}
