/*package com.emp.controller;

import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

import jakarta.servlet.http.HttpServletRequest;

public class CustomErrorController implements ErrorController {

    @RequestMapping("/error")
    public String handleError(HttpServletRequest request, Model model) {
        // You can optionally add the status code or message
        Object status = request.getAttribute("javax.servlet.error.status_code");
        model.addAttribute("status", status);
        return "error"; // This corresponds to templates/error.html
    }
}*/
