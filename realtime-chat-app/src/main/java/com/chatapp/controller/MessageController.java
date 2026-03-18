package com.chatapp.controller;

import com.chatapp.model.ChatMessage;
import com.chatapp.service.FileStorageService;
import com.chatapp.service.MessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/messages")
@CrossOrigin(origins = "*")
public class MessageController {
    
    @Autowired
    private MessageService messageService;
    
    @Autowired
    private FileStorageService fileStorageService;
    
    @GetMapping("/chat/{userId1}/{userId2}")
    public ResponseEntity<List<ChatMessage>> getChatHistory(@PathVariable Long userId1, 
                                                             @PathVariable Long userId2) {
        return ResponseEntity.ok(messageService.getChatHistory(userId1, userId2));
    }
    
    @GetMapping("/room/{roomId}")
    public ResponseEntity<List<ChatMessage>> getRoomMessages(@PathVariable String roomId) {
        return ResponseEntity.ok(messageService.getRoomMessages(roomId));
    }
    
    @GetMapping("/unread/{userId}")
    public ResponseEntity<List<ChatMessage>> getUnreadMessages(@PathVariable Long userId) {
        return ResponseEntity.ok(messageService.getUnreadMessages(userId));
    }
    
    @PutMapping("/{messageId}/read")
    public ResponseEntity<?> markAsRead(@PathVariable Long messageId) {
        messageService.markAsRead(messageId);
        Map<String, String> response = new HashMap<>();
        response.put("message", "Message marked as read");
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/upload")
    public ResponseEntity<?> uploadFile(@RequestParam("file") MultipartFile file,
                                       @RequestParam("senderId") Long senderId,
                                       @RequestParam(value = "receiverId", required = false) Long receiverId,
                                       @RequestParam(value = "roomId", required = false) String roomId) {
        try {
            String fileUrl = fileStorageService.storeFile(file);
            String fileType = fileStorageService.getFileType(file);
            
            ChatMessage chatMessage = new ChatMessage();
            chatMessage.setSenderId(senderId);
            chatMessage.setReceiverId(receiverId);
            chatMessage.setRoomId(roomId);
            chatMessage.setFileUrl(fileUrl);
            chatMessage.setFileName(file.getOriginalFilename());
            chatMessage.setFileType(fileType);
            chatMessage.setContent("Sent a " + (fileType.equals("IMAGE") ? "photo" : "file"));
            chatMessage.setType(ChatMessage.MessageType.valueOf(fileType));
            
            Map<String, Object> response = new HashMap<>();
            response.put("fileUrl", fileUrl);
            response.put("fileName", file.getOriginalFilename());
            response.put("fileType", fileType);
            response.put("message", "File uploaded successfully");
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to upload file: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}
