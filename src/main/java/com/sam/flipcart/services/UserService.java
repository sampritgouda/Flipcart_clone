package com.sam.flipcart.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


import com.sam.flipcart.dao.UserRepository;
import com.sam.flipcart.entities.User;

@Service
public class UserService {

	@Autowired
	private UserRepository userRepository;
	
	@Autowired
	private EmailService emailService;
	
	public User saveUser(User user)
	{
		return userRepository.save(user);
	}
	
	public User addUser(User user)
	{
		if(user.getRole().equals("ROLE_AGENT"))
		{
			emailService.sendDeliveryAgentConfirmation(user.getEmailAdress(), user.getFirstname()+" " +user.getLastName());
		}
		return userRepository.save(user);
	}
	
	public	User findByEmail(String email)
	{
		return userRepository.findByEmailAdress(email);
	}

	public void updateUser(User currentUser) {
		userRepository.save(currentUser);
		
	}

	public Long countAll() {
		// TODO Auto-generated method stub
		return userRepository.count();
	}

	public List<User> findAll() {
		
		 return userRepository.findAll();
	}

	public User findById(int id) {
		
		return userRepository.findById(id).orElseThrow();
	}

	public void deleteUserById(int id) {
		userRepository.deleteById(null);
		
	}

	public void deleteUser(User user) {
		userRepository.delete(user);
		
	}
	
	public List<User> getAvailableAgents() {
	    return userRepository.findByRoleAndIsAvailable("ROLE_AGENT", true);
	}

}
