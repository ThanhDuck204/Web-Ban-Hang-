package com.example.controller.controller;

import com.example.controller.model.CartItem;
import com.example.controller.model.LoyaltyPoints;
import com.example.controller.model.Order;
import com.example.controller.model.User;
import com.example.controller.model.Voucher;
import com.example.controller.repository.LoyaltyPointsRepository;
import com.example.controller.repository.UserRepository;
import com.example.controller.repository.VoucherRepository;
import com.example.controller.service.CartService;
import com.example.controller.service.OrderService;
import com.example.controller.service.RewardsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Controller xử lý thanh toán và đặt hàng.
 */
@Controller
@RequestMapping("/checkout")
public class CheckoutController {

    @Autowired
    private CartService cartService;

    @Autowired
    private OrderService orderService;

    @Autowired
    private LoyaltyPointsRepository loyaltyPointsRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RewardsService rewardsService;

    @Autowired
    private VoucherRepository voucherRepository;

    /**
     * Hiển thị trang thanh toán với phí giao hàng.
     * Nếu user authenticated, lấy danh sách voucher chưa dùng của user.
     */
    @GetMapping
    @PreAuthorize("hasRole('USER')")
    public String showCheckoutForm(Model model) {
        List<CartItem> cartItems = cartService.getCartItems();
        double totalPrice = cartService.getTotalPrice();
        double shippingFee = cartService.getShippingFee();
        boolean freeShipping = cartService.isFreeShipping();
        int earnedPoints = (int) (totalPrice / 10000);

        model.addAttribute("cartItems", cartItems);
        model.addAttribute("totalPrice", totalPrice);
        model.addAttribute("shippingFee", shippingFee);
        model.addAttribute("freeShipping", freeShipping);
        model.addAttribute("totalWithShipping", totalPrice + shippingFee);
        model.addAttribute("earnedPoints", earnedPoints);

        // Lấy voucher cho USER đã đăng nhập
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal())) {
            Optional<User> userOpt = userRepository.findByUsername(auth.getName());
            if (userOpt.isPresent()) {
                User user = userOpt.get();
                List<Voucher> unusedVouchers = rewardsService.getUnusedVouchers(user);
                model.addAttribute("user", user);
                model.addAttribute("unusedVouchers", unusedVouchers);
                model.addAttribute("isAuthenticated", true);
            }
        }

        return "cart/checkout";
    }

    /**
     * Xử lý đặt hàng: validate, tạo order, lưu điểm tích lũy, xóa giỏ hàng.
     * Hỗ trợ áp dụng tối đa 1 voucher của user hiện tại.
     */
    @PostMapping("/submit")
    @PreAuthorize("hasRole('USER')")
    public String submitOrder(
            @RequestParam String customerType,
            @RequestParam String customerName,
            @RequestParam String phoneNumber,
            @RequestParam(required = false) String email,
            @RequestParam String deliveryMethod,
            @RequestParam(required = false, defaultValue = "0") int usePoints,
            @RequestParam(required = false) Long selectedVoucherId,
            Model model) {

        if (customerName == null || customerName.trim().isEmpty()) {
            addCheckoutError(model, "Vui lòng nhập họ và tên");
            return "cart/checkout";
        }

        if (phoneNumber == null || phoneNumber.trim().isEmpty()) {
            addCheckoutError(model, "Vui lòng nhập số điện thoại");
            return "cart/checkout";
        }

        List<CartItem> cartItems = cartService.getCartItems();
        double shippingFee = cartService.getShippingFee();
        double totalPrice = cartService.getTotalPrice();
        double voucherDiscount = 0;
        Long appliedVoucherId = null;

        // Kiểm tra và áp dụng voucher nếu user chọn
        if (selectedVoucherId != null && selectedVoucherId > 0) {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal())) {
                Optional<User> userOpt = userRepository.findByUsername(auth.getName());
                if (userOpt.isPresent()) {
                    User user = userOpt.get();
                    Optional<Voucher> voucherOpt = voucherRepository.findById(selectedVoucherId);

                    if (voucherOpt.isPresent()) {
                        Voucher voucher = voucherOpt.get();

                        // Kiểm tra: voucher thuộc user hiện tại
                        if (!voucher.getUser().getId().equals(user.getId())) {
                            addCheckoutError(model, "Voucher không hợp lệ cho tài khoản của bạn");
                            return "cart/checkout";
                        }

                        // Kiểm tra: voucher chưa dùng
                        if (voucher.getUsed() != null && voucher.getUsed()) {
                            addCheckoutError(model, "Voucher này đã được sử dụng");
                            return "cart/checkout";
                        }

                        // Trừ tiền từ tổng
                        voucherDiscount = Math.min(voucher.getDiscountAmount(), totalPrice + shippingFee);
                        appliedVoucherId = selectedVoucherId;

                        // Không cho phép tổng tiền âm
                        totalPrice = Math.max(0, totalPrice - voucherDiscount);
                        if (totalPrice <= 0) {
                            totalPrice = cartService.getTotalPrice() + shippingFee - voucherDiscount;
                            totalPrice = Math.max(0, totalPrice);
                        }
                    }
                }
            }
        }

        // Tạo order + lưu điểm tích lũy tự động
        // Lấy user đã đăng nhập để liên kết với điểm tích lũy
        User currentUser = null;
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal())) {
            Optional<User> userOpt = userRepository.findByUsername(auth.getName());
            if (userOpt.isPresent()) {
                currentUser = userOpt.get();
            }
        }

        Order order = orderService.createOrder(
                customerName.trim(), phoneNumber.trim(), email, shippingFee, cartItems, usePoints, currentUser);

        // Lưu voucher được sử dụng
        if (appliedVoucherId != null) {
            order.setVoucherId(appliedVoucherId);
            order.setDiscountAmount(voucherDiscount);

            // Đánh dấu voucher là đã dùng
            Optional<Voucher> voucherOpt = voucherRepository.findById(appliedVoucherId);
            if (voucherOpt.isPresent()) {
                Voucher voucher = voucherOpt.get();
                voucher.markAsUsed();
                voucherRepository.save(voucher);
            }
        }

        // Lưu order với voucher info
        orderService.saveOrder(order);

        cartService.clearCart();

        return "redirect:/checkout/confirmation/" + order.getId();
    }

    /**
     * Trang xác nhận đơn hàng.
     */
    @GetMapping("/confirmation/{orderId}")
    public String showOrderConfirmation(@PathVariable Long orderId, Model model) {
        Order order = orderService.getOrderById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + orderId));

        double totalAmount = order.getOrderDetails().stream()
                .mapToDouble(detail -> {
                    double discount = detail.getProduct().getDiscount() != null
                            ? detail.getProduct().getDiscount()
                            : 0;
                    return detail.getProduct().getPrice() * (1 - discount / 100.0) * detail.getQuantity();
                })
                .sum();

        double shippingFee = order.getShippingFee() != null ? order.getShippingFee() : 0;
        double voucherDiscount = order.getDiscountAmount() != null ? order.getDiscountAmount() : 0;
        double finalTotal = totalAmount + shippingFee - voucherDiscount;
        finalTotal = Math.max(0, finalTotal);

        int earnedPoints = (int) (totalAmount / 10000);

        model.addAttribute("order", order);
        model.addAttribute("totalAmount", totalAmount);
        model.addAttribute("shippingFee", shippingFee);
        model.addAttribute("voucherDiscount", voucherDiscount);
        model.addAttribute("totalWithShipping", totalAmount + shippingFee);
        model.addAttribute("finalTotal", finalTotal);
        model.addAttribute("earnedPoints", earnedPoints);

        return "cart/order-confirmation";
    }

    /**
     * Helper: thêm thông tin lỗi + dữ liệu giỏ hàng vào model khi có lỗi validate
     */
    private void addCheckoutError(Model model, String errorMessage) {
        model.addAttribute("error", errorMessage);
        model.addAttribute("cartItems", cartService.getCartItems());
        model.addAttribute("totalPrice", cartService.getTotalPrice());
        model.addAttribute("shippingFee", cartService.getShippingFee());
        model.addAttribute("freeShipping", cartService.isFreeShipping());
        model.addAttribute("totalWithShipping", cartService.getTotalPrice() + cartService.getShippingFee());
        model.addAttribute("earnedPoints", (int) (cartService.getTotalPrice() / 10000));

        // Lấy voucher cho USER nếu authenticated
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal())) {
            Optional<User> userOpt = userRepository.findByUsername(auth.getName());
            if (userOpt.isPresent()) {
                User user = userOpt.get();
                List<Voucher> unusedVouchers = rewardsService.getUnusedVouchers(user);
                model.addAttribute("user", user);
                model.addAttribute("unusedVouchers", unusedVouchers);
                model.addAttribute("isAuthenticated", true);
            }
        }
    }

    /**
     * API Kiểm tra điểm tích lũy bằng số điện thoại
     */
    @GetMapping("/check-points")
    @ResponseBody
    public Map<String, Object> checkPoints(@RequestParam String phoneNumber) {
        Map<String, Object> response = new HashMap<>();
        Optional<LoyaltyPoints> lp = loyaltyPointsRepository.findByPhoneNumber(phoneNumber.trim());

        if (lp.isPresent()) {
            response.put("success", true);
            response.put("points", lp.get().getTotalPoints());
        } else {
            response.put("success", false);
            response.put("points", 0);
        }
        return response;
    }
}
