package com.example.controller.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Entity lưu điểm tích lũy của khách hàng.
 * Điểm được tính: mỗi 10.000đ = 1 điểm, tích dồn theo SĐT hoặc email.
 */
@Setter
@Getter
@RequiredArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "loyalty_points")
public class LoyaltyPoints {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Số điện thoại khách hàng (dùng để tra cứu)
     */
    @Column(name = "phone_number")
    private String phoneNumber;

    /**
     * Email khách hàng (dùng để tra cứu)
     */
    @Column(name = "email")
    private String email;

    /**
     * Tổng điểm tích lũy của khách hàng (cộng dồn qua các đơn hàng)
     */
    @Column(name = "total_points", nullable = false)
    private Integer totalPoints = 0;

    /**
     * Tài khoản người dùng liên kết (optional - nếu user đã đăng nhập)
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    /**
     * Thời gian tạo/cập nhật bản ghi
     */
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (totalPoints == null) totalPoints = 0;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
