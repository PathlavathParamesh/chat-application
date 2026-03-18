package com.chatapp.controller;

import com.chatapp.model.User;
import com.chatapp.model.UserStatus;
import com.chatapp.service.FileStorageService;
import com.chatapp.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*")
public class UserController {
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private FileStorageService fileStorageService;
    
    @GetMapping
    public ResponseEntity<List<User>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }
    
    @GetMapping("/except/{userId}")
    public ResponseEntity<List<User>> getAllUsersExcept(@PathVariable Long userId) {
        return ResponseEntity.ok(userService.getAllUsersExcept(userId));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<?> getUserById(@PathVariable Long id) {
        return userService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/status/all")
    public ResponseEntity<List<UserStatus>> getAllUserStatuses() {
        return ResponseEntity.ok(userService.getAllUserStatuses());
    }
    
    @GetMapping("/status/online")
    public ResponseEntity<List<UserStatus>> getOnlineUsers() {
        return ResponseEntity.ok(userService.getOnlineUsers());
    }
    
    @GetMapping("/status/{userId}")
    public ResponseEntity<UserStatus> getUserStatus(@PathVariable Long userId) {
        return ResponseEntity.ok(userService.getUserStatus(userId));
    }
    
    @PutMapping("/status/{userId}")
    public ResponseEntity<?> updateUserStatus(@PathVariable Long userId, 
                                              @RequestParam Boolean isOnline) {
        userService.updateUserStatus(userId, isOnline);
        Map<String, String> response = new HashMap<>();
        response.put("message", "Status updated successfully");
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/{userId}/profile-picture")
    public ResponseEntity<?> uploadProfilePicture(@PathVariable Long userId,
                                                  @RequestParam("file") MultipartFile file) {
        try {
            String fileUrl = fileStorageService.storeFile(file);
            User updatedUser = userService.updateProfilePicture(userId, fileUrl);
            
            Map<String, String> response = new HashMap<>();
            response.put("message", "Profile picture updated successfully");
            response.put("profilePicture", updatedUser.getProfilePicture());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to upload profile picture");
            return ResponseEntity.badRequest().body(error);
        }
    }
}
