package com.chatapp.service;

import com.chatapp.model.User;
import com.chatapp.model.UserStatus;
import com.chatapp.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class UserService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    public User registerUser(User user) {
        if (userRepository.existsByUsername(user.getUsername())) {
            throw new RuntimeException("Username already exists");
        }
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new RuntimeException("Email already exists");
        }
        
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return userRepository.save(user);
    }
    
    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }
    
    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }
    
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }
    
    public List<User> getAllUsersExcept(Long userId) {
        return userRepository.findAllExceptCurrentUser(userId);
    }
    
    @Transactional
    public void updateUserStatus(Long userId, Boolean isOnline) {
        userRepository.updateUserStatus(userId, isOnline, LocalDateTime.now());
    }
    
    public List<UserStatus> getOnlineUsers() {
        return userRepository.findByIsOnline(true).stream()
                .map(this::convertToUserStatus)
                .collect(Collectors.toList());
    }
    
    public List<UserStatus> getAllUserStatuses() {
        return userRepository.findAll().stream()
                .map(this::convertToUserStatus)
                .collect(Collectors.toList());
    }
    
    public UserStatus getUserStatus(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return convertToUserStatus(user);
    }
    
    private UserStatus convertToUserStatus(User user) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return new UserStatus(
                user.getId(),
                user.getUsername(),
                user.getIsOnline(),
                user.getLastSeen() != null ? user.getLastSeen().format(formatter) : "",
                user.getProfilePicture()
        );
    }
    
    public User updateProfilePicture(Long userId, String pictureUrl) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setProfilePicture(pictureUrl);
        return userRepository.save(user);
    }
}
