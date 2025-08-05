package com.sam.flipcart.services;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import com.sam.flipcart.dao.WishlistRepository;
import com.sam.flipcart.entities.User;


import jakarta.servlet.http.HttpSession;
import org.springframework.ui.Model;

@ControllerAdvice
public class GlobalModelAttributes {

    @Autowired
    private NotificationService notificationService;
    
    @Autowired
    private WishlistRepository wishlistRepository;

    @ModelAttribute
    public void addGlobalAttributes(Model model, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user != null) {
            int count = notificationService.getUnseenNotificationCount(user.getId());
            int countWish = wishlistRepository.countByUserId(user.getId());
            model.addAttribute("notificationCount", count);
            model.addAttribute("wishlistCount", countWish);
        }
    }
}
