package com.example.controller.controller;

import com.example.controller.model.LoyaltyPoints;
import com.example.controller.model.User;
import com.example.controller.service.LoyaltyService;
import com.example.controller.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

/**
 * Controller tra cứu điểm tích lũy theo tài khoản người dùng đăng nhập.
 * Chỉ USER đã đăng nhập mới có thể truy cập.
 */
@Controller
@RequestMapping("/loyalty")
public class LoyaltyController {

    @Autowired
    private UserService userService;
    
    @Autowired
    private LoyaltyService loyaltyService;

    /**
     * Hiển thị trang tra cứu điểm tích lũy của user hiện tại.
     * Yêu cầu USER phải đăng nhập.
     */
    @GetMapping
    @PreAuthorize("hasRole('USER')")
    public String showLoyaltyPage(Model model) {
        // Lấy authentication từ security context
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth != null && auth.isAuthenticated()) {
            String username = auth.getName();
            Optional<User> userOpt = userService.getUserByUsername(username);

            if (userOpt.isPresent()) {
                User user = userOpt.get();
                model.addAttribute("user", user);
                
                // Tìm điểm tích lũy từ bảng loyalty_points theo email hoặc phone
                Optional<LoyaltyPoints> loyaltyOpt = loyaltyService.lookupPoints(
                    user.getPhoneNumber(), 
                    user.getEmail()
                );
                
                int currentPoints = 0;
                if (loyaltyOpt.isPresent()) {
                    currentPoints = loyaltyOpt.get().getTotalPoints();
                }
                
                model.addAttribute("currentPoints", currentPoints);
            }
        }

        return "loyalty/lookup";
    }

    /**
     * Xử lý tra cứu điểm tích lũy theo SĐT hoặc email (deprecated).
     * Không sử dụng trong UI nữa, nhưng giữ lại cho compatibility.
     */
    @GetMapping("/lookup")
    public String lookupPoints(
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) String email,
            Model model) {
        // Redirect to main loyalty page for authenticated users
        return "redirect:/loyalty";
    }
}
