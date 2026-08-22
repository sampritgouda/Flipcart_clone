package com.sam.flipcart.controller;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.sam.flipcart.entities.User;
import com.sam.flipcart.services.EmailService;
import com.sam.flipcart.services.UserService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;


@Controller
public class SignupController {

    @Autowired
    private EmailService emailService;
    
    @Autowired
    private UserService userService;
    
    @GetMapping("/loginuser")
    public String showlogin(Model model) {
      model.addAttribute("css","signup");
        return "login";
    }
    
    @GetMapping("/signup")
    public String showSignup(Model model) {
    	model.addAttribute("css","signup");
    	return "signup";
    }

    @PostMapping("/signup")
    public String sendOrVerifyOtp(@RequestParam("email") String email,
                                  @RequestParam(value = "otp", required = false) String otp,
                                  Model model,
                                  HttpSession session) {

        if (otp == null) {
           User existuser = userService.findByEmail(email);
           if(existuser != null)
           {
        	   model.addAttribute("error","User with this email already exists!");
           }
           else
           {
                try {
                    int generatedOtp = emailService.sendOTP(email);
                    session.setAttribute("otp", generatedOtp);
                    model.addAttribute("otpSent", true);
                } catch (Exception e) {
                    model.addAttribute("error", "Failed to send OTP email: " + e.getMessage());
                }
           }
           session.setAttribute("email", email);
           model.addAttribute("email", email);
           model.addAttribute("css", "signup");
            return "signup";
        } else {
           
            Object sessionOtpObj = session.getAttribute("otp");
            String sessionOtp = sessionOtpObj != null ? String.valueOf(sessionOtpObj) : "";

            if (sessionOtp.equals(otp)) {
            	
            	 User user = new User();
            	  user.setEmailAdress(email);  // match your entity field exactly

            	  model.addAttribute("user", user);
                session.removeAttribute("otp");
                model.addAttribute("css", "signup");
                return "additional-info"; 
            } else {
                model.addAttribute("otpSent", true);
                model.addAttribute("email", email);
                model.addAttribute("error", "Invalid OTP. Please try again.");
                model.addAttribute("css", "signup");
                return "signup";
            }
        }
    }
    
    
    
    @PostMapping("/complete-signup")
    public String completeSignup(@Valid @ModelAttribute("user") User user,
                                 BindingResult result,
                                 Model model,
                                 HttpSession session) {

        if (result.hasErrors()) {
            return "additional-information"; // form page name
        }

        user.setEmailAdress(user.getEmailAdress().toLowerCase()); 
        user.setRole("ROLE_USER");

        userService.saveUser(user);

        System.out.println(user);
        session.setAttribute("user", user);
        return "redirect:/home";
    }
    
    @PostMapping("/loginuser")
    public String loginWithOtp(@RequestParam("email") String email,
                               @RequestParam(value = "otp", required = false) String otp,
                               Model model,
                               HttpSession session,
                               HttpServletResponse response) {

        // Step 1: Check if email exists
        User user = userService.findByEmail(email);
        if (otp == null) {
            if (user == null) {
                model.addAttribute("emailError", "Account with this email does not exist.");
                model.addAttribute("css", "signup");
                return "login";
            }

            // Step 2: Send OTP if user exists
            try {
                int generatedOtp = emailService.sendOTP(email);
                session.setAttribute("otp", generatedOtp);
                session.setAttribute("email", email);
                model.addAttribute("otpSent", true);
            } catch (Exception e) {
                model.addAttribute("error", "Failed to send OTP email: " + e.getMessage());
            }
            model.addAttribute("email", email);
            model.addAttribute("css", "signup");
            return "login";
        } else {
            // Step 3: Validate OTP
            int sessionOtp = (int) session.getAttribute("otp");
            if (Integer.toString(sessionOtp).equals(otp)) {
                User logedinuser = userService.findByEmail(email);
                session.setAttribute("user", logedinuser);

                // ✅ Set email and dummy password cookies
                Cookie emailCookie = new Cookie("user_email", email);
                emailCookie.setMaxAge(60 * 60 * 24 * 7); // 7 days
                emailCookie.setPath("/");
                response.addCookie(emailCookie);

                Cookie dummyPasswordCookie = new Cookie("user_password", "otp-auth");
                dummyPasswordCookie.setMaxAge(60 * 60 * 24 * 7);
                dummyPasswordCookie.setPath("/");
                response.addCookie(dummyPasswordCookie);
                System.out.println(logedinuser.getFirstname());
                if(logedinuser.getRole().equals("ROLE_ADMIN"))
                {
                	return "redirect:/admin/dashboard";
                }
                else if(logedinuser.getRole().equals("ROLE_AGENT"))
                {
                	return "redirect:/agent/dashboard";
                }

                return "redirect:/home";
            } else {
                model.addAttribute("error", "Invalid OTP. Please try again.");
                model.addAttribute("otpSent", true);
                model.addAttribute("email", email);
                model.addAttribute("css", "signup");
                return "login";
            }
        }
    }
    
    @GetMapping("/logout")
    public String logout(HttpSession session, HttpServletResponse response) {
        session.invalidate();

        Cookie emailCookie = new Cookie("user_email", null);
        emailCookie.setMaxAge(0);
        emailCookie.setPath("/");
        response.addCookie(emailCookie);

        Cookie passwordCookie = new Cookie("user_password", null);
        passwordCookie.setMaxAge(0);
        passwordCookie.setPath("/");
        response.addCookie(passwordCookie);

        return "redirect:/home";
    }



}
