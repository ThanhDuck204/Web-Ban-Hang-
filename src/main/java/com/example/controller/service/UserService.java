package com.example.controller.service;

import com.example.controller.model.Role;
import com.example.controller.model.User;
import com.example.controller.repository.RoleRepository;
import com.example.controller.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class UserService implements UserDetailsService {
    
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    
    /**
     * Load user by username từ database
     * Implement từ UserDetailsService interface
     */
    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with username: " + username));
        
        return org.springframework.security.core.userdetails.User.builder()
                .username(user.getUsername())
                .password(user.getPassword())
                .authorities(getAuthorities(user.getRoles()))
                .accountLocked(!user.getEnabled())
                .build();
    }
    
    /**
     * Register user mới
     * Default role = USER
     */
    public User registerNewUser(User user) {
        // Validate username/email not exist
        if (userRepository.existsByUsername(user.getUsername())) {
            throw new RuntimeException("Username already exists: " + user.getUsername());
        }
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new RuntimeException("Email already exists: " + user.getEmail());
        }
        
        // Mã hóa password
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        
        // Set default role = USER
        Role userRole = roleRepository.findByName(Role.RoleName.USER)
                .orElseThrow(() -> new RuntimeException("Role USER not found"));
        user.setRoles(Set.of(userRole));
        
        // Set default enabled = true
        user.setEnabled(true);
        user.setPoints(0);
        
        return userRepository.save(user);
    }
    
    /**
     * Lấy user theo username
     */
    public Optional<User> getUserByUsername(String username) {
        return userRepository.findByUsername(username);
    }
    
    /**
     * Lấy user theo email
     */
    public Optional<User> getUserByEmail(String email) {
        return userRepository.findByEmail(email);
    }
    
    /**
     * Lấy user theo ID
     */
    public Optional<User> getUserById(Long id) {
        return userRepository.findById(id);
    }
    
    /**
     * Cập nhật user
     */
    public User updateUser(User user) {
        return userRepository.save(user);
    }
    
    /**
     * Thay đổi password
     */
    public void changePassword(User user, String newPassword) {
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }
    
    /**
     * Cộng điểm cho user
     */
    public void addPoints(User user, int points) {
        user.setPoints(user.getPoints() + points);
        userRepository.save(user);
    }
    
    /**
     * Trừ điểm từ user
     */
    public void deductPoints(User user, int points) {
        int currentPoints = user.getPoints();
        if (currentPoints >= points) {
            user.setPoints(currentPoints - points);
            userRepository.save(user);
        } else {
            throw new RuntimeException("Insufficient points. Current: " + currentPoints + ", Required: " + points);
        }
    }
    
    /**
     * Convert user roles to GrantedAuthority
     */
    private Collection<? extends GrantedAuthority> getAuthorities(Set<Role> roles) {
        return roles.stream()
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role.getName().name()))
                .collect(Collectors.toList());
    }
}
