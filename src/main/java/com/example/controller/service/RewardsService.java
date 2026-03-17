package com.example.controller.service;

import com.example.controller.model.LoyaltyPoints;
import com.example.controller.model.User;
import com.example.controller.model.Voucher;
import com.example.controller.repository.LoyaltyPointsRepository;
import com.example.controller.repository.UserRepository;
import com.example.controller.repository.VoucherRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class RewardsService {
    
    private final VoucherRepository voucherRepository;
    private final UserRepository userRepository;
    private final LoyaltyPointsRepository loyaltyPointsRepository;
    
    /**
     * Tỷ giá đổi điểm:
     * - 500 điểm = 50.000đ voucher
     * - 1000 điểm = 100.000đ voucher
     */
    public static final int POINTS_FOR_50K = 500;
    public static final long VOUCHER_50K = 50000L;
    
    public static final int POINTS_FOR_100K = 1000;
    public static final long VOUCHER_100K = 100000L;
    
    /**
     * Đổi điểm thành voucher 50.000đ (500 điểm)
     */
    public Voucher redeemSmallVoucher(User user) {
        // Lấy điểm từ bảng loyalty_points
        Optional<LoyaltyPoints> loyaltyOpt = findLoyaltyPointsByUser(user);
        if (loyaltyOpt.isEmpty()) {
            throw new RuntimeException("Không tìm thấy thông tin điểm tích lũy");
        }
        
        LoyaltyPoints loyaltyPoints = loyaltyOpt.get();
        int currentPoints = loyaltyPoints.getTotalPoints();
        
        // Validate điểm đủ
        if (currentPoints < POINTS_FOR_50K) {
            throw new RuntimeException("Bạn không đủ " + POINTS_FOR_50K + " điểm. Hiện có: " + currentPoints + " điểm");
        }
        
        // Trừ điểm trong bảng loyalty_points
        loyaltyPoints.setTotalPoints(currentPoints - POINTS_FOR_50K);
        loyaltyPointsRepository.save(loyaltyPoints);
        
        // Tạo voucher
        Voucher voucher = new Voucher();
        voucher.setUser(user);
        voucher.setDiscountAmount(VOUCHER_50K);
        voucher.setUsed(false);
        voucher.setReason("Đổi " + POINTS_FOR_50K + " điểm");
        
        return voucherRepository.save(voucher);
    }
    
    /**
     * Đổi điểm thành voucher 100.000đ (1000 điểm)
     */
    public Voucher redeemLargeVoucher(User user) {
        // Lấy điểm từ bảng loyalty_points
        Optional<LoyaltyPoints> loyaltyOpt = findLoyaltyPointsByUser(user);
        if (loyaltyOpt.isEmpty()) {
            throw new RuntimeException("Không tìm thấy thông tin điểm tích lũy");
        }
        
        LoyaltyPoints loyaltyPoints = loyaltyOpt.get();
        int currentPoints = loyaltyPoints.getTotalPoints();
        
        // Validate điểm đủ
        if (currentPoints < POINTS_FOR_100K) {
            throw new RuntimeException("Bạn không đủ " + POINTS_FOR_100K + " điểm. Hiện có: " + currentPoints + " điểm");
        }
        
        // Trừ điểm trong bảng loyalty_points
        loyaltyPoints.setTotalPoints(currentPoints - POINTS_FOR_100K);
        loyaltyPointsRepository.save(loyaltyPoints);
        
        // Tạo voucher
        Voucher voucher = new Voucher();
        voucher.setUser(user);
        voucher.setDiscountAmount(VOUCHER_100K);
        voucher.setUsed(false);
        voucher.setReason("Đổi " + POINTS_FOR_100K + " điểm");
        
        return voucherRepository.save(voucher);
    }
    
    /**
     * Lấy danh sách voucher chưa dùng của user
     */
    public List<Voucher> getUnusedVouchers(User user) {
        return voucherRepository.findByUserAndUsedFalse(user);
    }
    
    /**
     * Lấy danh sách voucher đã dùng của user
     */
    public List<Voucher> getUsedVouchers(User user) {
        return voucherRepository.findByUserAndUsedTrue(user);
    }
    
    /**
     * Lấy tất cả voucher của user
     */
    public List<Voucher> getAllVouchers(User user) {
        return voucherRepository.findByUser(user);
    }
    
    /**
     * Lấy số lượng voucher chưa dùng
     */
    public Long getUnusedVoucherCount(User user) {
        return voucherRepository.countByUserAndUsedFalse(user);
    }
    
    /**
     * Mark voucher as used (dùng trong checkout)
     */
    public void useVoucher(Voucher voucher) {
        voucher.markAsUsed();
        voucherRepository.save(voucher);
    }
    
    /**
     * Get voucher by ID and validate ownership
     */
    public Voucher getVoucherByIdAndUser(Long voucherId, User user) {
        Voucher voucher = voucherRepository.findById(voucherId)
                .orElseThrow(() -> new RuntimeException("Voucher not found"));
        
        if (!voucher.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Voucher không thuộc về người dùng này");
        }
        
        return voucher;
    }
    
    /**
     * Helper method: Tìm loyalty points theo user (email hoặc phone)
     */
    private Optional<LoyaltyPoints> findLoyaltyPointsByUser(User user) {
        // Tìm theo email trước
        if (user.getEmail() != null && !user.getEmail().trim().isEmpty()) {
            Optional<LoyaltyPoints> byEmail = loyaltyPointsRepository.findByEmail(user.getEmail().trim());
            if (byEmail.isPresent()) return byEmail;
        }
        
        // Tìm theo phone
        if (user.getPhoneNumber() != null && !user.getPhoneNumber().trim().isEmpty()) {
            Optional<LoyaltyPoints> byPhone = loyaltyPointsRepository.findByPhoneNumber(user.getPhoneNumber().trim());
            if (byPhone.isPresent()) return byPhone;
        }
        
        return Optional.empty();
    }
}
