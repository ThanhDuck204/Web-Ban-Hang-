package com.example.controller.service;

import com.example.controller.model.CartItem;
import com.example.controller.model.LoyaltyPoints;
import com.example.controller.model.Order;
import com.example.controller.model.OrderDetail;
import com.example.controller.model.User;
import com.example.controller.repository.LoyaltyPointsRepository;
import com.example.controller.repository.OrderRepository;
import com.example.controller.repository.OrderDetailRepository;
import com.example.controller.repository.ProductRepository;
import com.example.controller.model.Product;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Service xử lý logic đặt hàng và lưu điểm tích lũy.
 */
@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderDetailRepository orderDetailRepository;

    @Autowired
    private LoyaltyPointsRepository loyaltyPointsRepository;

    @Autowired
    private ProductRepository productRepository;

    /**
     * Tạo đơn hàng mới, lưu vào DB và tích điểm cho khách hàng.
     * Điểm tích lũy: mỗi 10.000đ = 1 điểm (làm tròn xuống).
     *
     * @param customerName tên khách hàng
     * @param phoneNumber  số điện thoại (dùng để tích điểm)
     * @param email        email (dùng để tích điểm)
     * @param shippingFee  phí giao hàng
     * @param cartItems    danh sách sản phẩm trong giỏ
     * @param usePoints    điểm KH muốn sử dụng (vd: 1000 điểm = 100k)
     * @return đơn hàng vừa tạo
     */
    @Transactional
    public Order createOrder(String customerName, String phoneNumber, String email,
            double shippingFee, List<CartItem> cartItems, int usePoints) {
        return createOrder(customerName, phoneNumber, email, shippingFee, cartItems, usePoints, null);
    }

    /**
     * Tạo đơn hàng mới, lưu vào DB và tích điểm cho khách hàng.
     * Bản này hỗ trợ tích điểm cho cả số điện thoại và tài khoản người dùng.
     * Điểm tích lũy: mỗi 10.000đ = 1 điểm (làm tròn xuống).
     *
     * @param customerName tên khách hàng
     * @param phoneNumber  số điện thoại (dùng để tích điểm)
     * @param email        email (dùng để tích điểm)
     * @param shippingFee  phí giao hàng
     * @param cartItems    danh sách sản phẩm trong giỏ
     * @param usePoints    điểm KH muốn sử dụng (vd: 1000 điểm = 100k)
     * @param user         tài khoản người dùng đã đăng nhập (optional)
     * @return đơn hàng vừa tạo
     */
    @Transactional
    public Order createOrder(String customerName, String phoneNumber, String email,
            double shippingFee, List<CartItem> cartItems, int usePoints, User user) {
        // Áp dụng tối đa 1 voucher (1000 điểm = 100.000đ) mỗi lần mua
        double discountAmount = 0;
        if (usePoints >= 1000) {
            usePoints = 1000; // Cap at 1000 points
            discountAmount = 100000.0; // Fixed discount amount for 1 voucher
            // Trừ điểm của tài khoản
            deductLoyaltyPoints(phoneNumber, email, usePoints);
        } else {
            usePoints = 0; // Prevent invalid point usage
        }

        // Tạo Order entity
        Order order = new Order();
        order.setCustomerName(customerName);
        order.setPhoneNumber(phoneNumber);
        order.setEmail(email);
        order.setShippingFee(shippingFee);
        order.setDiscountAmount(discountAmount);

        Order savedOrder = orderRepository.save(order);

        // Tạo OrderDetail cho từng sản phẩm
        List<OrderDetail> orderDetails = new ArrayList<>();
        for (CartItem cartItem : cartItems) {
            OrderDetail orderDetail = new OrderDetail();
            // Lấy lại từ DB để update tồn kho an toàn nhất
            Product product = productRepository.findById(cartItem.getProduct().getId()).orElse(cartItem.getProduct());

            orderDetail.setProduct(product);
            orderDetail.setQuantity(cartItem.getQuantity());
            orderDetail.setOrder(savedOrder);
            orderDetails.add(orderDetailRepository.save(orderDetail));

            // Trừ số lượng promoStock
            if (product.getPromoStock() != null && product.getPromoStock() >= cartItem.getQuantity()) {
                product.setPromoStock(product.getPromoStock() - cartItem.getQuantity());
            } else if (product.getPromoStock() != null) {
                product.setPromoStock(0);
            }
            productRepository.save(product);
        }

        savedOrder.setOrderDetails(orderDetails);

        // Tính điểm tích lũy
        double totalAmount = orderDetails.stream()
                .mapToDouble(detail -> {
                    double discount = detail.getProduct().getDiscount() != null
                            ? detail.getProduct().getDiscount()
                            : 0;
                    return detail.getProduct().getPrice() * (1 - discount / 100.0) * detail.getQuantity();
                })
                .sum();

        int earnedPoints = (int) (totalAmount / 10000);

        // Lưu điểm tích lũy (cộng dồn nếu đã có)
        // Tích điểm cho cả số điện thoại và tài khoản (nếu user đã đăng nhập)
        saveLoyaltyPoints(phoneNumber, email, earnedPoints, user);

        return savedOrder;
    }

    /**
     * Trừ điểm tích lũy khi user sử dụng.
     */
    private void deductLoyaltyPoints(String phoneNumber, String email, int usedPoints) {
        if (usedPoints <= 0)
            return;
        Optional<LoyaltyPoints> existing = Optional.empty();
        if (phoneNumber != null && !phoneNumber.trim().isEmpty()) {
            existing = loyaltyPointsRepository.findByPhoneNumber(phoneNumber.trim());
        }
        if (!existing.isPresent() && email != null && !email.trim().isEmpty()) {
            existing = loyaltyPointsRepository.findByEmail(email.trim());
        }

        existing.ifPresent(lp -> {
            int newTotal = lp.getTotalPoints() - usedPoints;
            lp.setTotalPoints(newTotal < 0 ? 0 : newTotal);
            loyaltyPointsRepository.save(lp);
        });
    }

    /**
     * Lưu/cộng dồn điểm tích lũy cho khách hàng (ví dụ sau khi đặt hàng thành
     * công).
     * Ưu tiên tìm theo SĐT, sau đó theo email, hoặc theo tài khoản user.
     * Nếu user đã đăng nhập, cũng cập nhật điểm cho user account.
     * 
     * @param phoneNumber số điện thoại khách hàng
     * @param email email khách hàng
     * @param earnedPoints điểm tích lũy từ đơn hàng
     * @param user user account đã đăng nhập (optional, có thể null)
     */
    private void saveLoyaltyPoints(String phoneNumber, String email, int earnedPoints, User user) {
        if (earnedPoints <= 0)
            return;

        // 1. Lưu/cộng điểm theo SĐT hoặc email
        saveLoyaltyPointsByPhoneOrEmail(phoneNumber, email, earnedPoints, user);

        // 2. Nếu user đã đăng nhập, cũng cộng điểm cho user account
        if (user != null) {
            saveLoyaltyPointsByUser(user, earnedPoints);
        }
    }

    /**
     * Lưu/cộng dồn điểm tích lũy theo SĐT/email.
     * Khi tạo bản ghi mới, cũng liên kết với user account nếu có.
     */
    private void saveLoyaltyPointsByPhoneOrEmail(String phoneNumber, String email, int earnedPoints, User user) {
        // Tìm bản ghi hiện tại theo SĐT hoặc email
        Optional<LoyaltyPoints> existing = Optional.empty();

        if (phoneNumber != null && !phoneNumber.trim().isEmpty()) {
            existing = loyaltyPointsRepository.findByPhoneNumber(phoneNumber.trim());
        }
        if (!existing.isPresent() && email != null && !email.trim().isEmpty()) {
            existing = loyaltyPointsRepository.findByEmail(email.trim());
        }

        if (existing.isPresent()) {
            // Cộng dồn điểm
            LoyaltyPoints lp = existing.get();
            lp.setTotalPoints(lp.getTotalPoints() + earnedPoints);
            // Cập nhật SĐT/email nếu thiếu
            if (lp.getPhoneNumber() == null && phoneNumber != null)
                lp.setPhoneNumber(phoneNumber);
            if (lp.getEmail() == null && email != null)
                lp.setEmail(email);
            // Liên kết với user nếu chưa có
            if (lp.getUser() == null && user != null)
                lp.setUser(user);
            loyaltyPointsRepository.save(lp);
        } else {
            // Tạo bản ghi mới
            LoyaltyPoints lp = new LoyaltyPoints();
            lp.setPhoneNumber(phoneNumber);
            lp.setEmail(email);
            lp.setTotalPoints(earnedPoints);
            lp.setUser(user); // Liên kết với user nếu có
            loyaltyPointsRepository.save(lp);
        }
    }

    /**
     * Lưu/cộng dồn điểm tích lũy theo user account.
     * Tìm bản ghi của user, nếu không có thì tạo mới.
     */
    private void saveLoyaltyPointsByUser(User user, int earnedPoints) {
        // Tìm bản ghi hiện tại theo user
        Optional<LoyaltyPoints> existing = loyaltyPointsRepository.findByUser(user);

        if (existing.isPresent()) {
            // Cộng dồn điểm
            LoyaltyPoints lp = existing.get();
            lp.setTotalPoints(lp.getTotalPoints() + earnedPoints);
            loyaltyPointsRepository.save(lp);
        } else {
            // Tạo bản ghi mới cho user
            LoyaltyPoints lp = new LoyaltyPoints();
            lp.setUser(user);
            lp.setPhoneNumber(user.getPhoneNumber()); // Sử dụng SĐT từ user profile nếu có
            lp.setEmail(user.getEmail());
            lp.setTotalPoints(earnedPoints);
            loyaltyPointsRepository.save(lp);
        }
    }

    public Optional<Order> getOrderById(Long orderId) {
        return orderRepository.findById(orderId);
    }

    /**
     * Lưu hoặc cập nhật đơn hàng (được sử dụng sau khi áp dụng voucher).
     *
     * @param order đơn hàng cần lưu
     * @return đơn hàng đã lưu
     */
    public Order saveOrder(Order order) {
        return orderRepository.save(order);
    }
}
