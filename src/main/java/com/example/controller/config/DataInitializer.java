package com.example.controller.config;

import com.example.controller.model.Role;
import com.example.controller.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
public class DataInitializer {
    
    private final RoleRepository roleRepository;
    
    /**
     * Seed các role nếu chưa tồn tại
     * Chỉ chạy 1 lần khi application startup
     */
    @Bean
    public CommandLineRunner initRoles() {
        return args -> {
            // Kiểm tra và tạo ADMIN role
            if (roleRepository.findByName(Role.RoleName.ADMIN).isEmpty()) {
                Role adminRole = new Role();
                adminRole.setName(Role.RoleName.ADMIN);
                adminRole.setDescription("Administrator - Quản lý toàn bộ hệ thống");
                roleRepository.save(adminRole);
                System.out.println("✓ Created ADMIN role");
            }
            
            // Kiểm tra và tạo MANAGER role
            if (roleRepository.findByName(Role.RoleName.MANAGER).isEmpty()) {
                Role managerRole = new Role();
                managerRole.setName(Role.RoleName.MANAGER);
                managerRole.setDescription("Manager - Quản lý sản phẩm");
                roleRepository.save(managerRole);
                System.out.println("✓ Created MANAGER role");
            }
            
            // Kiểm tra và tạo USER role
            if (roleRepository.findByName(Role.RoleName.USER).isEmpty()) {
                Role userRole = new Role();
                userRole.setName(Role.RoleName.USER);
                userRole.setDescription("User - Người dùng thường");
                roleRepository.save(userRole);
                System.out.println("✓ Created USER role");
            }
            
            System.out.println("✓ All roles initialized");
        };
    }
}
