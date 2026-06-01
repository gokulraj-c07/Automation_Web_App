package com.functions.project.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import com.functions.project.models.User;
import com.functions.project.services.UserService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @GetMapping("/signup")
    public String signupPage() {
        return "signup";
    }

    @GetMapping("/forgot-password")
    public String forgotPasswordPage() {
        return "forgotpassword";
    }

    @PostMapping("/signup")
    public String signup(
            @RequestParam String name,
            @RequestParam String email,
            @RequestParam String password,
            Model model) {

        try {

            User user = new User();

            user.setName(name);
            user.setEmail(email);
            user.setPassword(password);

            userService.registerUser(user);

            model.addAttribute(
                    "success",
                    "Registration Successful");

            return "login";

        } catch (Exception e) {

            model.addAttribute(
                    "error",
                    "Email already exists");

            return "signup";
        }
    }

    @PostMapping("/login")
    public String login(
            @RequestParam String email,
            @RequestParam String password,
            HttpSession session,
            Model model) {

        User user = userService.loginUser(email, password);

        if (user != null) {

            session.setAttribute(
                    "loggedInUser",
                    user);

            return "redirect:/";
        }

        model.addAttribute(
                "error",
                "Invalid Email or Password");

        return "login";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {

        session.invalidate();

        return "redirect:/auth/login";
    }

    @PostMapping("/forgot-password")
    public String forgotPassword(
            @RequestParam String email,
            @RequestParam String newPassword,
            Model model) {

        String result = userService.forgotPassword(
                email,
                newPassword);

        model.addAttribute(
                "success",
                result);

        return "login";
    }
}