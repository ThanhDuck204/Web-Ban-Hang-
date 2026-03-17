package com.example.controller.controller;

import com.example.controller.model.LoyaltyPoints;
import com.example.controller.model.User;
import com.example.controller.model.Voucher;
import com.example.controller.service.LoyaltyService;
import com.example.controller.service.RewardsService;
import com.example.controller.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;

@Controller
@RequestMapping("/rewards")
@RequiredArgsConstructor
@PreAuthorize("hasRole('USER')")
public class RewardsController {
    
    private final RewardsService rewardsService;
    private final UserService userService;
    private final LoyaltyService loyaltyService;
    
    /**
     * Trang điểm tích lũy và đổi voucher (USER only)
     */
    @GetMapping
    public String showRewardsPage(@RequestParam(required = false) String message,
                                  @RequestParam(required = false) String error,
                                  Model model) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        
        User user = userService.getUserByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        // Lấy điểm từ bảng loyalty_points thay vì users.points
        int currentPoints = 0;
        LoyaltyPoints loyaltyPoints = loyaltyService.lookupPoints(user.getPhoneNumber(), user.getEmail()).orElse(null);
        if (loyaltyPoints != null) {
            currentPoints = loyaltyPoints.getTotalPoints();
        }
        
        // Get vouchers
        List<Voucher> unusedVouchers = rewardsService.getUnusedVouchers(user);
        List<Voucher> usedVouchers = rewardsService.getUsedVouchers(user);
        
        // Get prices
        int pointsFor50k = RewardsService.POINTS_FOR_50K;
        int pointsFor100k = RewardsService.POINTS_FOR_100K;
        long price50k = RewardsService.VOUCHER_50K;
        long price100k = RewardsService.VOUCHER_100K;
        
        model.addAttribute("user", user);
        model.addAttribute("currentPoints", currentPoints);
        model.addAttribute("unusedVouchers", unusedVouchers);
        model.addAttribute("usedVouchers", usedVouchers);
        model.addAttribute("pointsFor50k", pointsFor50k);
        model.addAttribute("pointsFor100k", pointsFor100k);
        model.addAttribute("price50k", price50k);
        model.addAttribute("price100k", price100k);
        
        if (message != null) {
            model.addAttribute("success", message);
        }
        if (error != null) {
            model.addAttribute("error", error);
        }
        
        return "rewards/points";
    }
    
    /**
     * Đổi 500 điểm → 50.000đ voucher
     */
    @PostMapping("/redeem-50k")
    public String redeemSmallVoucher(RedirectAttributes redirectAttributes) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String username = authentication.getName();
            
            User user = userService.getUserByUsername(username)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            
            rewardsService.redeemSmallVoucher(user);
            
            redirectAttributes.addFlashAttribute("success",
                    "Đổi thành công! 500 điểm → Voucher giảm 50.000đ");
            return "redirect:/rewards";
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/rewards";
        }
    }
    
    /**
     * Đổi 1000 điểm → 100.000đ voucher
     */
    @PostMapping("/redeem-100k")
    public String redeemLargeVoucher(RedirectAttributes redirectAttributes) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String username = authentication.getName();
            
            User user = userService.getUserByUsername(username)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            
            rewardsService.redeemLargeVoucher(user);
            
            redirectAttributes.addFlashAttribute("success",
                    "Đổi thành công! 1000 điểm → Voucher giảm 100.000đ");
            return "redirect:/rewards";
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/rewards";
        }
    }
}
