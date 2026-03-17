package com.example.controller.repository;

import com.example.controller.model.LoyaltyPoints;
import com.example.controller.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository để truy vấn điểm tích lũy theo SĐT, email, hoặc user account.
 */
@Repository
public interface LoyaltyPointsRepository extends JpaRepository<LoyaltyPoints, Long> {

    /**
     * Tìm điểm tích lũy theo số điện thoại
     */
    Optional<LoyaltyPoints> findByPhoneNumber(String phoneNumber);

    /**
     * Tìm điểm tích lũy theo email
     */
    Optional<LoyaltyPoints> findByEmail(String email);

    /**
     * Tìm điểm tích lũy theo user account
     */
    Optional<LoyaltyPoints> findByUser(User user);

    /**
     * Tìm điểm tích lũy theo SĐT hoặc email (tra cứu linh hoạt)
     */
    List<LoyaltyPoints> findByPhoneNumberOrEmail(String phoneNumber, String email);
}
