package com.chatapp.websocket;

import com.chatapp.model.ChatMessage;
import com.chatapp.model.UserStatus;
import com.chatapp.service.MessageService;
import com.chatapp.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.time.LocalDateTime;

@Controller
public class ChatWebSocketController {
    
    @Autowired
    private SimpMessagingTemplate messagingTemplate;
    
    @Autowired
    private MessageService messageService;
    
    @Autowired
    private UserService userService;
    
    @MessageMapping("/chat.sendMessage")
    public void sendMessage(@Payload ChatMessage chatMessage) {
        // Set timestamp
        chatMessage.setTimestamp(LocalDateTime.now());
        
        // Save message to database (except typing indicators)
        if (chatMessage.getType() != ChatMessage.MessageType.TYPING) {
            messageService.saveMessage(chatMessage);
        }
        
        // Send to specific user or broadcast to room
        if (chatMessage.getReceiverId() != null) {
            // Private message
            messagingTemplate.convertAndSendToUser(
                chatMessage.getReceiverUsername(),
                "/queue/messages",
                chatMessage
            );
            // Also send to sender for confirmation
            messagingTemplate.convertAndSendToUser(
                chatMessage.getSenderUsername(),
                "/queue/messages",
                chatMessage
            );
        } else if (chatMessage.getRoomId() != null) {
            // Group message
            messagingTemplate.convertAndSend(
                "/topic/room/" + chatMessage.getRoomId(),
                chatMessage
            );
        }
    }
    
    @MessageMapping("/chat.addUser")
    @SendTo("/topic/public")
    public ChatMessage addUser(@Payload ChatMessage chatMessage,
                               SimpMessageHeaderAccessor headerAccessor) {
        // Add username in web socket session
        headerAccessor.getSessionAttributes().put("username", chatMessage.getSenderUsername());
        headerAccessor.getSessionAttributes().put("userId", chatMessage.getSenderId());
        
        // Update user status to online
        if (chatMessage.getSenderId() != null) {
            userService.updateUserStatus(chatMessage.getSenderId(), true);
        }
        
        chatMessage.setType(ChatMessage.MessageType.JOIN);
        chatMessage.setTimestamp(LocalDateTime.now());
        
        // Broadcast user status update
        broadcastUserStatus(chatMessage.getSenderId(), true);
        
        return chatMessage;
    }
    
    @MessageMapping("/chat.typing")
    public void userTyping(@Payload ChatMessage chatMessage) {
        chatMessage.setType(ChatMessage.MessageType.TYPING);
        chatMessage.setTimestamp(LocalDateTime.now());
        
        // Send typing indicator to specific user
        if (chatMessage.getReceiverUsername() != null) {
            messagingTemplate.convertAndSendToUser(
                chatMessage.getReceiverUsername(),
                "/queue/typing",
                chatMessage
            );
        } else if (chatMessage.getRoomId() != null) {
            // Send to room
            messagingTemplate.convertAndSend(
                "/topic/room/" + chatMessage.getRoomId() + "/typing",
                chatMessage
            );
        }
    }
    
    @MessageMapping("/chat.status")
    public void updateUserStatus(@Payload UserStatus userStatus) {
        // Update user status in database
        if (userStatus.getUserId() != null) {
            userService.updateUserStatus(userStatus.getUserId(), userStatus.getIsOnline());
        }
        
        // Broadcast status to all users
        broadcastUserStatus(userStatus.getUserId(), userStatus.getIsOnline());
    }
    
    private void broadcastUserStatus(Long userId, Boolean isOnline) {
        UserStatus userStatus = userService.getUserStatus(userId);
        messagingTemplate.convertAndSend("/topic/user-status", userStatus);
    }
}
