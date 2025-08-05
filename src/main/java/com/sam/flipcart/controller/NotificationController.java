package com.sam.flipcart.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.sam.flipcart.dao.NotificationRepository;
import com.sam.flipcart.entities.Notification;

@Controller
public class NotificationController {
	
	@Autowired
	private NotificationRepository notificationRepository;

	@GetMapping("/notification/read/{id}")
	public String markNotificationAsRead(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
	    Notification notification = notificationRepository.findById(id).orElse(null);
	    if (notification != null) {
	        notification.setUnread(false);
	        notificationRepository.save(notification);
	        
	        return "redirect:" + notification.getRedirectUrl();
	    }
	    return "redirect:/notifications";
	}

}
