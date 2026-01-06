package com.emp.controller;


import java.util.Date;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.emp.model.User;
import com.emp.service.UserService;

import jakarta.servlet.http.HttpSession;

@Controller

public class AuthController {

    @Autowired private UserService userService;

    
    @GetMapping("/")
    public String redirectToLogin() {
        return "redirect:/login";
    }
    
    // signup form load
    @GetMapping("/signup")
    public String showRegisterForm(Model model) {
        model.addAttribute("user", new User());   // <== this binds to th:object="${user}"
        return "signup";
    }

    // signup form submit handling
    @PostMapping("/signup")
    public String registerUser(@ModelAttribute("user") User user,BindingResult result, Model model) {
        if (result.hasErrors()) {
            return "signup"; // back to form with error messages
        }

        if (userService.existsByUsername(user.getUsername())) {    
        	model.addAttribute("error", "Username already exists.");
            return "signup";
        }

        userService.save(user);
        return "redirect:/login";
    }

 // login form + submit
    @GetMapping("/login")
    public String showLoginPage() {
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String username,
                        @RequestParam String password,
                        HttpSession session, Model model) {
        //User user = userService.findByUsername(username);
        User user = userService.findByUsernameWithTasks(username); // ✅ Updated fetch user

        if (user != null && password != null && password.equals(user.getPassword())) {
            session.setAttribute("loggedInUser", user);
            
            // ✅ Set lastLogin timestamp
            user.setLastLogin(new Date());
            userService.save(user);  // Save updated login time

            
            if ("ADMIN".equalsIgnoreCase(user.getRole())) {
                return "redirect:/admin/dashboard";
            } else if ("EMPLOYEE".equalsIgnoreCase(user.getRole())) {
                return "redirect:/employee/dashboard";
            } else {
                model.addAttribute("error", "Invalid user role");
                return "login";
            }
        }
        model.addAttribute("error", "Invalid credentials");
        return "login";
    }
    
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate(); // Clear all session data
        return "redirect:/login"; // Redirect to login page
    }

}
