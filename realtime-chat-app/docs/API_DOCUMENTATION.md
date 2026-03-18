# 🔌 API Documentation

Complete REST API and WebSocket endpoint documentation for the Real-Time Chat Application.

## Base URL
```
http://localhost:8080
```

## Authentication

Most endpoints require JWT authentication. Include the token in the Authorization header:

```
Authorization: Bearer <your-jwt-token>
```

---

## REST API Endpoints

### Authentication Endpoints

#### Register User
**Endpoint:** `POST /api/auth/register`

**Request Body:**
```json
{
  "username": "john_doe",
  "email": "john@example.com",
  "password": "password123"
}
```

**Success Response (200 OK):**
```json
{
  "message": "User registered successfully",
  "userId": 1,
  "username": "john_doe"
}
```

**Error Response (400 Bad Request):**
```json
{
  "error": "Username already exists"
}
```

---

#### Login User
**Endpoint:** `POST /api/auth/login`

**Request Body:**
```json
{
  "username": "john_doe",
  "password": "password123"
}
```

**Success Response (200 OK):**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "userId": 1,
  "username": "john_doe",
  "email": "john@example.com"
}
```

**Error Response (401 Unauthorized):**
```json
{
  "error": "Invalid credentials"
}
```

---

#### Logout User
**Endpoint:** `POST /api/auth/logout?userId={userId}`

**Parameters:**
- `userId` (required) - User ID to logout

**Success Response (200 OK):**
```json
{
  "message": "Logged out successfully"
}
```

---

### User Endpoints

#### Get All Users
**Endpoint:** `GET /api/users`

**Headers:**
```
Authorization: Bearer <token>
```

**Success Response (200 OK):**
```json
[
  {
    "id": 1,
    "username": "john_doe",
    "email": "john@example.com",
    "createdAt": "2024-01-15T10:30:00",
    "isOnline": true,
    "lastSeen": "2024-01-15T15:45:00",
    "profilePicture": "/uploads/abc123.jpg"
  },
  {
    "id": 2,
    "username": "jane_smith",
    "email": "jane@example.com",
    "createdAt": "2024-01-15T11:00:00",
    "isOnline": false,
    "lastSeen": "2024-01-15T14:30:00",
    "profilePicture": null
  }
]
```

---

#### Get All Users Except Current
**Endpoint:** `GET /api/users/except/{userId}`

**Path Parameters:**
- `userId` - Current user's ID to exclude

**Headers:**
```
Authorization: Bearer <token>
```

**Success Response (200 OK):**
```json
[
  {
    "id": 2,
    "username": "jane_smith",
    "email": "jane@example.com",
    "isOnline": false,
    "lastSeen": "2024-01-15T14:30:00"
  }
]
```

---

#### Get User by ID
**Endpoint:** `GET /api/users/{id}`

**Path Parameters:**
- `id` - User ID

**Headers:**
```
Authorization: Bearer <token>
```

**Success Response (200 OK):**
```json
{
  "id": 1,
  "username": "john_doe",
  "email": "john@example.com",
  "createdAt": "2024-01-15T10:30:00",
  "isOnline": true,
  "lastSeen": "2024-01-15T15:45:00",
  "profilePicture": "/uploads/abc123.jpg"
}
```

**Error Response (404 Not Found):**
```json
{
  "error": "User not found"
}
```

---

#### Get All User Statuses
**Endpoint:** `GET /api/users/status/all`

**Headers:**
```
Authorization: Bearer <token>
```

**Success Response (200 OK):**
```json
[
  {
    "userId": 1,
    "username": "john_doe",
    "isOnline": true,
    "lastSeen": "2024-01-15 15:45:00",
    "profilePicture": "/uploads/abc123.jpg"
  },
  {
    "userId": 2,
    "username": "jane_smith",
    "isOnline": false,
    "lastSeen": "2024-01-15 14:30:00",
    "profilePicture": null
  }
]
```

---

#### Get Online Users
**Endpoint:** `GET /api/users/status/online`

**Headers:**
```
Authorization: Bearer <token>
```

**Success Response (200 OK):**
```json
[
  {
    "userId": 1,
    "username": "john_doe",
    "isOnline": true,
    "lastSeen": "2024-01-15 15:45:00",
    "profilePicture": "/uploads/abc123.jpg"
  }
]
```

---

#### Get User Status
**Endpoint:** `GET /api/users/status/{userId}`

**Path Parameters:**
- `userId` - User ID

**Headers:**
```
Authorization: Bearer <token>
```

**Success Response (200 OK):**
```json
{
  "userId": 1,
  "username": "john_doe",
  "isOnline": true,
  "lastSeen": "2024-01-15 15:45:00",
  "profilePicture": "/uploads/abc123.jpg"
}
```

---

#### Update User Status
**Endpoint:** `PUT /api/users/status/{userId}?isOnline={true|false}`

**Path Parameters:**
- `userId` - User ID

**Query Parameters:**
- `isOnline` - Boolean (true/false)

**Headers:**
```
Authorization: Bearer <token>
```

**Success Response (200 OK):**
```json
{
  "message": "Status updated successfully"
}
```

---

#### Upload Profile Picture
**Endpoint:** `POST /api/users/{userId}/profile-picture`

**Path Parameters:**
- `userId` - User ID

**Headers:**
```
Authorization: Bearer <token>
Content-Type: multipart/form-data
```

**Form Data:**
- `file` - Image file

**Success Response (200 OK):**
```json
{
  "message": "Profile picture updated successfully",
  "profilePicture": "/uploads/xyz789.jpg"
}
```

---

### Message Endpoints

#### Get Chat History
**Endpoint:** `GET /api/messages/chat/{userId1}/{userId2}`

**Path Parameters:**
- `userId1` - First user ID
- `userId2` - Second user ID

**Headers:**
```
Authorization: Bearer <token>
```

**Success Response (200 OK):**
```json
[
  {
    "id": 1,
    "senderId": 1,
    "senderUsername": "john_doe",
    "receiverId": 2,
    "receiverUsername": "jane_smith",
    "content": "Hello!",
    "timestamp": "2024-01-15T15:00:00",
    "type": "CHAT",
    "isRead": true,
    "fileUrl": null,
    "fileName": null,
    "fileType": null
  },
  {
    "id": 2,
    "senderId": 2,
    "senderUsername": "jane_smith",
    "receiverId": 1,
    "receiverUsername": "john_doe",
    "content": "Hi there!",
    "timestamp": "2024-01-15T15:01:00",
    "type": "CHAT",
    "isRead": true,
    "fileUrl": null,
    "fileName": null,
    "fileType": null
  }
]
```

---

#### Get Room Messages
**Endpoint:** `GET /api/messages/room/{roomId}`

**Path Parameters:**
- `roomId` - Room/Group ID

**Headers:**
```
Authorization: Bearer <token>
```

**Success Response (200 OK):**
```json
[
  {
    "id": 10,
    "senderId": 1,
    "senderUsername": "john_doe",
    "roomId": "room_123",
    "content": "Hello everyone!",
    "timestamp": "2024-01-15T15:00:00",
    "type": "CHAT",
    "fileUrl": null
  }
]
```

---

#### Get Unread Messages
**Endpoint:** `GET /api/messages/unread/{userId}`

**Path Parameters:**
- `userId` - User ID

**Headers:**
```
Authorization: Bearer <token>
```

**Success Response (200 OK):**
```json
[
  {
    "id": 5,
    "senderId": 2,
    "senderUsername": "jane_smith",
    "receiverId": 1,
    "receiverUsername": "john_doe",
    "content": "Are you there?",
    "timestamp": "2024-01-15T15:30:00",
    "type": "CHAT",
    "isRead": false
  }
]
```

---

#### Mark Message as Read
**Endpoint:** `PUT /api/messages/{messageId}/read`

**Path Parameters:**
- `messageId` - Message ID

**Headers:**
```
Authorization: Bearer <token>
```

**Success Response (200 OK):**
```json
{
  "message": "Message marked as read"
}
```

---

#### Upload File/Image
**Endpoint:** `POST /api/messages/upload`

**Headers:**
```
Authorization: Bearer <token>
Content-Type: multipart/form-data
```

**Form Data:**
- `file` - File to upload (required)
- `senderId` - Sender user ID (required)
- `receiverId` - Receiver user ID (optional)
- `roomId` - Room ID for group messages (optional)

**Success Response (200 OK):**
```json
{
  "fileUrl": "/uploads/file_abc123.pdf",
  "fileName": "document.pdf",
  "fileType": "FILE",
  "message": "File uploaded successfully"
}
```

**Error Response (400 Bad Request):**
```json
{
  "error": "Failed to upload file: File size exceeds limit"
}
```

---

## WebSocket Endpoints

### Connection

**Endpoint:** `ws://localhost:8080/ws`

**Protocol:** STOMP over SockJS

**JavaScript Connection:**
```javascript
const socket = new SockJS('http://localhost:8080/ws');
const stompClient = Stomp.over(socket);

stompClient.connect({}, function(frame) {
    console.log('Connected: ' + frame);
    
    // Subscribe to channels here
});
```

---

### Subscriptions

#### Personal Message Queue
**Topic:** `/user/queue/messages`

**Purpose:** Receive private messages sent to this user

**Subscription:**
```javascript
stompClient.subscribe('/user/queue/messages', function(message) {
    const chatMessage = JSON.parse(message.body);
    console.log('Received message:', chatMessage);
});
```

**Message Format:**
```json
{
  "id": 123,
  "senderId": 2,
  "senderUsername": "jane_smith",
  "receiverId": 1,
  "receiverUsername": "john_doe",
  "content": "Hello!",
  "timestamp": "2024-01-15T15:00:00",
  "type": "CHAT",
  "fileUrl": null,
  "fileName": null,
  "fileType": null
}
```

---

#### Typing Indicators
**Topic:** `/user/queue/typing`

**Purpose:** Receive typing indicators

**Subscription:**
```javascript
stompClient.subscribe('/user/queue/typing', function(message) {
    const typingMessage = JSON.parse(message.body);
    console.log(typingMessage.senderUsername + ' is typing...');
});
```

---

#### User Status Updates
**Topic:** `/topic/user-status`

**Purpose:** Receive online/offline status updates

**Subscription:**
```javascript
stompClient.subscribe('/topic/user-status', function(message) {
    const userStatus = JSON.parse(message.body);
    console.log('User status updated:', userStatus);
});
```

**Message Format:**
```json
{
  "userId": 2,
  "username": "jane_smith",
  "isOnline": true,
  "lastSeen": "2024-01-15 15:45:00",
  "profilePicture": null
}
```

---

#### Public Messages
**Topic:** `/topic/public`

**Purpose:** Receive JOIN/LEAVE notifications

**Subscription:**
```javascript
stompClient.subscribe('/topic/public', function(message) {
    const announcement = JSON.parse(message.body);
    console.log('Public message:', announcement);
});
```

---

### Sending Messages

#### Send Chat Message
**Destination:** `/app/chat.sendMessage`

**Payload:**
```json
{
  "senderId": 1,
  "senderUsername": "john_doe",
  "receiverId": 2,
  "receiverUsername": "jane_smith",
  "content": "Hello!",
  "type": "CHAT"
}
```

**JavaScript:**
```javascript
const chatMessage = {
    senderId: currentUser.id,
    senderUsername: currentUser.username,
    receiverId: selectedUser.id,
    receiverUsername: selectedUser.username,
    content: "Hello!",
    type: "CHAT"
};

stompClient.send("/app/chat.sendMessage", {}, JSON.stringify(chatMessage));
```

---

#### Add User (Join)
**Destination:** `/app/chat.addUser`

**Payload:**
```json
{
  "senderId": 1,
  "senderUsername": "john_doe",
  "type": "JOIN"
}
```

**JavaScript:**
```javascript
stompClient.send("/app/chat.addUser", {}, JSON.stringify({
    senderId: currentUser.id,
    senderUsername: currentUser.username,
    type: "JOIN"
}));
```

---

#### Send Typing Indicator
**Destination:** `/app/chat.typing`

**Payload:**
```json
{
  "senderId": 1,
  "senderUsername": "john_doe",
  "receiverUsername": "jane_smith",
  "type": "TYPING"
}
```

**JavaScript:**
```javascript
stompClient.send("/app/chat.typing", {}, JSON.stringify({
    senderId: currentUser.id,
    senderUsername: currentUser.username,
    receiverUsername: selectedUser.username,
    type: "TYPING"
}));
```

---

#### Update User Status
**Destination:** `/app/chat.status`

**Payload:**
```json
{
  "userId": 1,
  "isOnline": true
}
```

**JavaScript:**
```javascript
stompClient.send("/app/chat.status", {}, JSON.stringify({
    userId: currentUser.id,
    isOnline: true
}));
```

---

## Message Types

- `CHAT` - Regular text message
- `IMAGE` - Image message
- `FILE` - File attachment
- `JOIN` - User joined notification
- `LEAVE` - User left notification
- `TYPING` - Typing indicator

---

## Error Codes

### HTTP Status Codes

- `200 OK` - Request successful
- `201 Created` - Resource created successfully
- `400 Bad Request` - Invalid request data
- `401 Unauthorized` - Authentication required or failed
- `403 Forbidden` - Access denied
- `404 Not Found` - Resource not found
- `500 Internal Server Error` - Server error

---

## Rate Limiting

Currently, there are no rate limits. For production deployment, consider implementing:

- Login attempts: 5 per minute
- Message sending: 60 per minute
- File uploads: 10 per hour
- API calls: 100 per minute

---

## Testing with cURL

### Register User
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"testuser","email":"test@example.com","password":"password123"}'
```

### Login
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"testuser","password":"password123"}'
```

### Get Users (with token)
```bash
curl -X GET http://localhost:8080/api/users \
  -H "Authorization: Bearer YOUR_JWT_TOKEN_HERE"
```

---

## WebSocket Testing

Use browser console or tools like:
- **Postman** (WebSocket support)
- **wscat** command-line tool
- **Browser DevTools** → Network → WS tab

---

**For more information, refer to the source code and README.md**
