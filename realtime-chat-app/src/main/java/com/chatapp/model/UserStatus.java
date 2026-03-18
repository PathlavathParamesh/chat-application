package com.chatapp.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserStatus {
    
    private Long userId;
    private String username;
    private Boolean isOnline;
    private String lastSeen;
    private String profilePicture;
}
