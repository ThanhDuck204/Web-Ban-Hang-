package com.example.controller.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "vouchers")
public class Voucher {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    /**
     * Số tiền giảm giá (50000 hoặc 100000)
     */
    @Column(name = "discount_amount", nullable = false)
    private Long discountAmount;
    
    /**
     * Trạng thái: true = đã dùng, false = chưa dùng
     */
    @Column(name = "used", nullable = false)
    private Boolean used = false;
    
    /**
     * Thời gian tạo voucher
     */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    /**
     * Thời gian sử dụng voucher (null nếu chưa dùng)
     */
    @Column(name = "used_at")
    private LocalDateTime usedAt;
    
    /**
     * Lý do tạo voucher (VD: "Đổi 500 điểm")
     */
    @Column(name = "reason")
    private String reason;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (used == null) used = false;
    }
    
    /**
     * Mark voucher as used
     */
    public void markAsUsed() {
        this.used = true;
        this.usedAt = LocalDateTime.now();
    }
}
