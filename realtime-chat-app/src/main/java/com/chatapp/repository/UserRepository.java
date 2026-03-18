package com.chatapp.repository;

import com.chatapp.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    Optional<User> findByUsername(String username);
    
    Optional<User> findByEmail(String email);
    
    Boolean existsByUsername(String username);
    
    Boolean existsByEmail(String email);
    
    List<User> findByIsOnline(Boolean isOnline);
    
    @Modifying
    @Query("UPDATE User u SET u.isOnline = :status, u.lastSeen = :lastSeen WHERE u.id = :userId")
    void updateUserStatus(Long userId, Boolean status, LocalDateTime lastSeen);
    
    @Query("SELECT u FROM User u WHERE u.id != :userId ORDER BY u.username")
    List<User> findAllExceptCurrentUser(Long userId);
}
