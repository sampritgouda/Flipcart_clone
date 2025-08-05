package com.sam.flipcart.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import com.sam.flipcart.entities.NotificationRequest;
import com.sam.flipcart.entities.User;
import com.sam.flipcart.services.NotificationRequestService;

import jakarta.servlet.http.HttpSession;

import org.springframework.ui.Model;

import java.security.Principal;
import java.util.Map;
import java.util.List;

@Controller
public class NotifyController {

    @Autowired
    private NotificationRequestService service;


    @PostMapping("/notify-me")
    @ResponseBody
    public ResponseEntity<String> notifyMe(@RequestBody Map<String, Long> payload, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Please login first.");
        }

        Long variantId = payload.get("variantId");
        if (variantId == null) {
            return ResponseEntity.badRequest().body("Variant ID missing.");
        }
        boolean alreadyRequested = service.existsByVariantIdAndEmail(variantId, user.getEmailAdress());
        if (alreadyRequested) {
        	System.out.println(alreadyRequested);
            return ResponseEntity.ok("You’ve already requested to be notified.");
        }

        service.saveNotifyRequest(user.getEmailAdress(), variantId);
        return ResponseEntity.ok("You will be notified when available.");
    }
    @GetMapping("/notifications")
    public String getNotifications(Model model, Principal principal) {
        String email = principal.getName(); // from Spring Security
        List<NotificationRequest> notifications = service.getUserNotifications(email);
        model.addAttribute("notifications", notifications);
        return "notification-page";
    }
}
