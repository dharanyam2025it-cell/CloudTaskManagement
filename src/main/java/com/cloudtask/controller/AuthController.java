package com.cloudtask.controller;

import com.cloudtask.model.User;
import com.cloudtask.service.UserService;
import com.cloudtask.util.AuthCookieUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
public class AuthController {

    private final UserService userService;
    private final AuthCookieUtil authCookieUtil;

    public AuthController(UserService userService, AuthCookieUtil authCookieUtil) {
        this.userService = userService;
        this.authCookieUtil = authCookieUtil;
    }

    @GetMapping("/login")
    public String loginPage(HttpServletRequest request) {
        if (authCookieUtil.getAuthenticatedUser(request).isPresent()) {
            return "redirect:/tasks";
        }
        return "login";
    }

    @PostMapping("/login")
    public String handleLogin(@RequestParam String username,
                              @RequestParam String password,
                              HttpServletRequest request,
                              HttpServletResponse response,
                              RedirectAttributes redirectAttributes) {
        Optional<User> userOpt = userService.authenticate(username, password);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            request.getSession().setAttribute("currentUser", user);
            authCookieUtil.setAuthCookie(response, user);
            return "redirect:/tasks";
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "Invalid username or password.");
            return "redirect:/login";
        }
    }

    @GetMapping("/register")
    public String registerPage(HttpServletRequest request) {
        if (authCookieUtil.getAuthenticatedUser(request).isPresent()) {
            return "redirect:/tasks";
        }
        return "register";
    }

    @PostMapping("/register")
    public String handleRegister(@RequestParam String username,
                                 @RequestParam String password,
                                 @RequestParam String fullName,
                                 HttpServletRequest request,
                                 HttpServletResponse response,
                                 RedirectAttributes redirectAttributes) {
        try {
            User user = userService.registerUser(username, password, fullName);
            request.getSession().setAttribute("currentUser", user);
            authCookieUtil.setAuthCookie(response, user);
            redirectAttributes.addFlashAttribute("successMessage", "Account created successfully! Welcome to CloudTask.");
            return "redirect:/tasks";
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/register";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Registration failed: " + e.getMessage());
            return "redirect:/register";
        }
    }

    @GetMapping("/logout")
    public String handleLogout(HttpServletRequest request, HttpServletResponse response) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        authCookieUtil.clearAuthCookie(response);
        return "redirect:/login?logout";
    }
}
