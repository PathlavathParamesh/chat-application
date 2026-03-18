package com.chatapp.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChatMessage {
    
    private Long id;
    private String senderUsername;
    private Long senderId;
    private String receiverUsername;
    private Long receiverId;
    private String roomId;
    private String content;
    private LocalDateTime timestamp;
    private MessageType type;
    private String fileUrl;
    private String fileName;
    private String fileType;
    private Boolean isRead;
    
    public enum MessageType {
        CHAT,
        JOIN,
        LEAVE,
        TYPING,
        FILE,
        IMAGE
    }
}
