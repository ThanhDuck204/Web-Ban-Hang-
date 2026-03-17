package com.example.controller.repository;

import com.example.controller.model.User;
import com.example.controller.model.Voucher;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VoucherRepository extends JpaRepository<Voucher, Long> {
    /**
     * Get all vouchers for a user
     */
    List<Voucher> findByUser(User user);
    
    /**
     * Get unused vouchers for a user
     */
    List<Voucher> findByUserAndUsedFalse(User user);
    
    /**
     * Get used vouchers for a user
     */
    List<Voucher> findByUserAndUsedTrue(User user);
    
    /**
     * Count unused vouchers for a user
     */
    Long countByUserAndUsedFalse(User user);
}
