package com.chatapp.service;

import com.chatapp.model.ChatMessage;
import com.chatapp.model.Message;
import com.chatapp.model.User;
import com.chatapp.repository.MessageRepository;
import com.chatapp.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class MessageService {
    
    @Autowired
    private MessageRepository messageRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    public Message saveMessage(ChatMessage chatMessage) {
        Message message = new Message();
        
        User sender = userRepository.findById(chatMessage.getSenderId())
                .orElseThrow(() -> new RuntimeException("Sender not found"));
        message.setSender(sender);
        
        if (chatMessage.getReceiverId() != null) {
            User receiver = userRepository.findById(chatMessage.getReceiverId())
                    .orElseThrow(() -> new RuntimeException("Receiver not found"));
            message.setReceiver(receiver);
        }
        
        message.setRoomId(chatMessage.getRoomId());
        message.setContent(chatMessage.getContent());
        message.setFileUrl(chatMessage.getFileUrl());
        message.setFileName(chatMessage.getFileName());
        message.setFileType(chatMessage.getFileType());
        message.setTimestamp(LocalDateTime.now());
        
        // Convert ChatMessage.MessageType to Message.MessageType
        if (chatMessage.getType() != null) {
            message.setMessageType(Message.MessageType.valueOf(chatMessage.getType().name()));
        }
        
        return messageRepository.save(message);
    }
    
    public List<ChatMessage> getChatHistory(Long userId1, Long userId2) {
        List<Message> messages = messageRepository.findChatMessages(userId1, userId2);
        return messages.stream()
                .map(this::convertToChatMessage)
                .collect(Collectors.toList());
    }
    
    public List<ChatMessage> getRoomMessages(String roomId) {
        List<Message> messages = messageRepository.findByRoomIdOrderByTimestampAsc(roomId);
        return messages.stream()
                .map(this::convertToChatMessage)
                .collect(Collectors.toList());
    }
    
    public List<ChatMessage> getUnreadMessages(Long userId) {
        List<Message> messages = messageRepository.findUnreadMessages(userId);
        return messages.stream()
                .map(this::convertToChatMessage)
                .collect(Collectors.toList());
    }
    
    public void markAsRead(Long messageId) {
        Message message = messageRepository.findById(messageId)
                .orElseThrow(() -> new RuntimeException("Message not found"));
        message.setIsRead(true);
        messageRepository.save(message);
    }
    
    private ChatMessage convertToChatMessage(Message message) {
        ChatMessage chatMessage = new ChatMessage();
        chatMessage.setId(message.getId());
        chatMessage.setSenderId(message.getSender().getId());
        chatMessage.setSenderUsername(message.getSender().getUsername());
        
        if (message.getReceiver() != null) {
            chatMessage.setReceiverId(message.getReceiver().getId());
            chatMessage.setReceiverUsername(message.getReceiver().getUsername());
        }
        
        chatMessage.setRoomId(message.getRoomId());
        chatMessage.setContent(message.getContent());
        chatMessage.setTimestamp(message.getTimestamp());
        chatMessage.setFileUrl(message.getFileUrl());
        chatMessage.setFileName(message.getFileName());
        chatMessage.setFileType(message.getFileType());
        chatMessage.setIsRead(message.getIsRead());
        
        // Convert Message.MessageType to ChatMessage.MessageType
        if (message.getMessageType() != null) {
            chatMessage.setType(ChatMessage.MessageType.valueOf(message.getMessageType().name()));
        }
        
        return chatMessage;
    }
}
