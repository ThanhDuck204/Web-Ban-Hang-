package com.example.controller.service;

import com.example.controller.model.LoyaltyPoints;
import com.example.controller.repository.LoyaltyPointsRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Service tra cứu và quản lý điểm tích lũy của khách hàng.
 */
@Service
public class LoyaltyService {

    @Autowired
    private LoyaltyPointsRepository loyaltyPointsRepository;

    /**
     * Tra cứu điểm tích lũy theo SĐT hoặc email.
     * Trả về bản ghi đầu tiên tìm được.
     *
     * @param phone SĐT khách hàng (có thể null)
     * @param email email khách hàng (có thể null)
     * @return Optional chứa thông tin điểm tích lũy
     */
    public Optional<LoyaltyPoints> lookupPoints(String phone, String email) {
        // Tìm theo SĐT trước
        if (phone != null && !phone.trim().isEmpty()) {
            Optional<LoyaltyPoints> byPhone = loyaltyPointsRepository.findByPhoneNumber(phone.trim());
            if (byPhone.isPresent()) return byPhone;
        }

        // Tìm theo email
        if (email != null && !email.trim().isEmpty()) {
            Optional<LoyaltyPoints> byEmail = loyaltyPointsRepository.findByEmail(email.trim());
            if (byEmail.isPresent()) return byEmail;
        }

        return Optional.empty();
    }

    /**
     * Lấy danh sách tất cả điểm tích lũy (dùng cho admin).
     */
    public List<LoyaltyPoints> getAllLoyaltyPoints() {
        return loyaltyPointsRepository.findAll();
    }
}
