package com.example.controller.controller;

import com.example.controller.model.User;
import com.example.controller.repository.UserRepository;
import com.example.controller.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping
@RequiredArgsConstructor
public class AuthController {
    
    private final UserService userService;
    private final UserRepository userRepository;
    
    /**
     * Trang login (với thông báo nếu vừa đăng ký)
     */
    @GetMapping("/login")
    public String showLoginPage(@RequestParam(required = false) String registered,
                                @RequestParam(required = false) String error,
                                Model model) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated() 
                && !authentication.getPrincipal().equals("anonymousUser")) {
            return "redirect:/";
        }
        
        if (registered != null) {
            model.addAttribute("success", "Đăng ký thành công! Vui lòng đăng nhập.");
        }
        
        if (error != null) {
            model.addAttribute("error", "Username hoặc password không chính xác.");
        }
        
        return "auth/login";
    }
    
    /**
     * Trang register
     */
    @GetMapping("/register")
    public String showRegisterPage(Model model) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated() 
                && !authentication.getPrincipal().equals("anonymousUser")) {
            return "redirect:/";
        }
        model.addAttribute("user", new User());
        return "auth/register";
    }
    
    /**
     * Handle registration với validation đầy đủ
     */
    @PostMapping("/register")
    public String registerUser(@Valid User user, BindingResult result, 
                               @RequestParam(required = false) String passwordConfirm,
                               RedirectAttributes redirectAttributes, Model model) {
        
        // Validate field errors từ @Valid
        if (result.hasErrors()) {
            return "auth/register";
        }
        
        // Validate username không trống
        if (user.getUsername() == null || user.getUsername().trim().isEmpty()) {
            model.addAttribute("error", "Username không được để trống");
            return "auth/register";
        }
        
        // Validate username length
        if (user.getUsername().length() < 3 || user.getUsername().length() > 50) {
            model.addAttribute("error", "Username phải từ 3-50 ký tự");
            return "auth/register";
        }
        
        // Validate password không trống
        if (user.getPassword() == null || user.getPassword().trim().isEmpty()) {
            model.addAttribute("error", "Password không được để trống");
            return "auth/register";
        }
        
        // Validate password length
        if (user.getPassword().length() < 6) {
            model.addAttribute("error", "Password phải tối thiểu 6 ký tự");
            return "auth/register";
        }
        
        // Validate password confirm
        if (passwordConfirm == null || !passwordConfirm.equals(user.getPassword())) {
            model.addAttribute("error", "Mật khẩu xác nhận không khớp");
            return "auth/register";
        }
        
        // Validate email format
        if (user.getEmail() != null && !user.getEmail().isEmpty()) {
            if (!user.getEmail().matches("^[A-Za-z0-9+_.-]+@([A-Za-z0-9.-]+)$")) {
                model.addAttribute("error", "Email không hợp lệ");
                return "auth/register";
            }
        }
        
        try {
            userService.registerNewUser(user);
            redirectAttributes.addFlashAttribute("success", 
                    "Đăng ký thành công! Vui lòng đăng nhập.");
            return "redirect:/login?registered=true";
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("user", user);
            return "auth/register";
        }
    }
    
    /**
     * Trang user profile
     */
    @GetMapping("/user/profile")
    public String showUserProfile(Model model) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }
        
        String username = authentication.getName();
        User user = userService.getUserByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        model.addAttribute("user", user);
        return "user/profile";
    }
}
