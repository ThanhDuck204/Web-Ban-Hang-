package com.example.controller.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

import java.util.List;

@Setter
@Getter
@RequiredArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "orders")
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String customerName;

    private String phoneNumber;

    private String email;

    @Column(name = "shipping_fee")
    private Double shippingFee;

    @Column(name = "discount_amount")
    private Double discountAmount; // Số tiền giảm giá nhờ voucher điểm tích lũy

    @Column(name = "voucher_id")
    private Long voucherId; // ID của voucher được sử dụng (nếu có)

    @Column(name = "created_at")
    private java.time.LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = java.time.LocalDateTime.now();
        if (shippingFee == null)
            shippingFee = 0.0;
        if (discountAmount == null)
            discountAmount = 0.0;
    }

    @OneToMany(mappedBy = "order")
    private List<OrderDetail> orderDetails;
}
