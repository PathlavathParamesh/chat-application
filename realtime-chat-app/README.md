# 💬 Real-Time Chat Application

A full-featured real-time chat application built with Spring Boot, WebSocket (STOMP), MySQL, and modern frontend technologies.

![Java](https://img.shields.io/badge/Java-17-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.0-brightgreen)
![MySQL](https://img.shields.io/badge/MySQL-8.0-blue)
![WebSocket](https://img.shields.io/badge/WebSocket-STOMP-purple)

## ✨ Features

### Core Features
- **Real-Time Messaging** - Instant message delivery using WebSocket and STOMP protocol
- **One-on-One Chat** - Private messaging between users
- **Online Status Indicators** - See who's online with real-time status updates
- **Typing Indicators** - Know when someone is composing a message
- **File & Image Sharing** - Upload and share files and images in conversations
- **Auto-Scrolling** - Smart auto-scroll with manual override
- **Message History** - Persistent message storage in MySQL
- **User Authentication** - Secure login/registration with JWT tokens
- **Password Encryption** - BCrypt password hashing
- **Responsive Design** - Works on desktop and mobile devices

### Technical Features
- WebSocket connection with automatic reconnection
- Message delivery confirmation
- Real-time user presence tracking
- File upload with type detection
- Search functionality for users
- Clean, modern UI with animations
- Error handling and validation
- Session management
- CORS configuration
- Security with Spring Security

## 🛠️ Technology Stack

### Backend
- **Java 17**
- **Spring Boot 3.2.0**
  - Spring Web
  - Spring WebSocket
  - Spring Data JPA
  - Spring Security
- **MySQL 8.0**
- **JWT** (JSON Web Tokens)
- **Lombok** - Reduce boilerplate code
- **Maven** - Dependency management

### Frontend
- **HTML5**
- **CSS3** (Modern design with gradients, animations)
- **Vanilla JavaScript**
- **SockJS** - WebSocket fallback
- **STOMP.js** - STOMP over WebSocket
- **Font Awesome** - Icons

## 📋 Prerequisites

Before you begin, ensure you have the following installed:
- **Java Development Kit (JDK) 17 or higher**
- **MySQL Server 8.0 or higher**
- **Maven 3.6 or higher**
- **Git** (optional, for cloning)
- **IDE** (IntelliJ IDEA, Eclipse, or VS Code recommended)

## 🚀 Installation & Setup

### 1. Clone the Repository

```bash
git clone <repository-url>
cd realtime-chat-app
```

### 2. Database Setup

#### Start MySQL Server
Ensure MySQL is running on your system.

#### Create Database
Run the SQL schema file to create the database and tables:

```bash
mysql -u root -p < database/schema.sql
```

Or manually execute the SQL commands:

```sql
CREATE DATABASE IF NOT EXISTS chatapp_db;
USE chatapp_db;
-- Then run all the CREATE TABLE statements from schema.sql
```

#### Configure Database Connection
Edit `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/chatapp_db?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC
spring.datasource.username=YOUR_MYSQL_USERNAME
spring.datasource.password=YOUR_MYSQL_PASSWORD
```

Replace `YOUR_MYSQL_USERNAME` and `YOUR_MYSQL_PASSWORD` with your MySQL credentials.

### 3. Build the Application

Using Maven:

```bash
mvn clean install
```

This will:
- Download all dependencies
- Compile the code
- Run tests (if any)
- Package the application as a JAR file

### 4. Run the Application

#### Option 1: Using Maven
```bash
mvn spring-boot:run
```

#### Option 2: Using JAR file
```bash
java -jar target/realtime-chat-1.0.0.jar
```

#### Option 3: From IDE
- Open the project in your IDE
- Run `RealtimeChatApplication.java` as a Java application

The application will start on **http://localhost:8080**

### 5. Access the Application

1. Open your browser and navigate to: **http://localhost:8080/register.html**
2. Create a new account
3. Login with your credentials
4. Start chatting!

## 📁 Project Structure

```
realtime-chat-app/
├── src/
│   ├── main/
│   │   ├── java/com/chatapp/
│   │   │   ├── config/              # Configuration classes
│   │   │   │   ├── WebSocketConfig.java
│   │   │   │   ├── SecurityConfig.java
│   │   │   │   ├── JwtAuthenticationFilter.java
│   │   │   │   └── FileUploadConfig.java
│   │   │   ├── controller/          # REST Controllers
│   │   │   │   ├── AuthController.java
│   │   │   │   ├── UserController.java
│   │   │   │   └── MessageController.java
│   │   │   ├── model/               # Entity & DTO classes
│   │   │   │   ├── User.java
│   │   │   │   ├── Message.java
│   │   │   │   ├── ChatMessage.java
│   │   │   │   └── UserStatus.java
│   │   │   ├── repository/          # JPA Repositories
│   │   │   │   ├── UserRepository.java
│   │   │   │   └── MessageRepository.java
│   │   │   ├── service/             # Business Logic
│   │   │   │   ├── JwtService.java
│   │   │   │   ├── UserService.java
│   │   │   │   ├── MessageService.java
│   │   │   │   ├── FileStorageService.java
│   │   │   │   └── UserDetailsServiceImpl.java
│   │   │   ├── websocket/           # WebSocket handlers
│   │   │   │   ├── ChatWebSocketController.java
│   │   │   │   └── WebSocketEventListener.java
│   │   │   └── RealtimeChatApplication.java
│   │   └── resources/
│   │       ├── application.properties
│   │       └── static/
│   │           ├── css/
│   │           │   └── style.css
│   │           ├── js/
│   │           │   ├── login.js
│   │           │   ├── register.js
│   │           │   └── chat.js
│   │           ├── index.html
│   │           ├── login.html
│   │           └── register.html
│   └── test/                        # Test classes
├── database/
│   └── schema.sql                   # Database schema
├── uploads/                         # File upload directory
├── pom.xml                          # Maven dependencies
└── README.md
```

## 🔧 Configuration

### Application Properties

Edit `src/main/resources/application.properties` to customize:

```properties
# Server Configuration
server.port=8080

# Database Configuration
spring.datasource.url=jdbc:mysql://localhost:3306/chatapp_db
spring.datasource.username=root
spring.datasource.password=yourpassword

# File Upload Configuration
spring.servlet.multipart.max-file-size=10MB
spring.servlet.multipart.max-request-size=10MB
file.upload-dir=uploads

# JWT Configuration
jwt.secret=YourSecretKeyForJWTTokenGenerationMustBeAtLeast256BitsLong123456789
jwt.expiration=86400000

# Logging
logging.level.com.chatapp=DEBUG
```

### Important Settings

- **Server Port**: Change `server.port` if 8080 is already in use
- **JWT Secret**: In production, use a strong, randomly generated secret
- **File Upload Size**: Adjust `max-file-size` based on your needs
- **Database**: Update credentials to match your MySQL setup

## 🎯 API Endpoints

### Authentication
- `POST /api/auth/register` - Register new user
- `POST /api/auth/login` - Login user
- `POST /api/auth/logout` - Logout user

### Users
- `GET /api/users` - Get all users
- `GET /api/users/{id}` - Get user by ID
- `GET /api/users/except/{userId}` - Get all users except current
- `GET /api/users/status/all` - Get all user statuses
- `GET /api/users/status/online` - Get online users
- `PUT /api/users/status/{userId}` - Update user status
- `POST /api/users/{userId}/profile-picture` - Upload profile picture

### Messages
- `GET /api/messages/chat/{userId1}/{userId2}` - Get chat history
- `GET /api/messages/room/{roomId}` - Get room messages
- `GET /api/messages/unread/{userId}` - Get unread messages
- `PUT /api/messages/{messageId}/read` - Mark message as read
- `POST /api/messages/upload` - Upload file/image

### WebSocket Endpoints
- `/ws` - WebSocket connection endpoint
- `/app/chat.sendMessage` - Send message
- `/app/chat.addUser` - User joins
- `/app/chat.typing` - Typing indicator
- `/app/chat.status` - Update status

## 🧪 Testing

### Manual Testing

1. **Register Multiple Users**
   - Open multiple browser windows/tabs
   - Register different users in each
   - Login with each user

2. **Test Real-Time Messaging**
   - Send messages from one user to another
   - Verify instant delivery

3. **Test File Sharing**
   - Upload images and files
   - Verify they appear correctly
   - Download files to verify integrity

4. **Test Online Status**
   - Login/logout users
   - Verify status updates in real-time

5. **Test Typing Indicators**
   - Start typing in one window
   - Verify indicator appears in other window

### Using Tools

#### Postman/Insomnia
Test REST API endpoints:

```json
POST http://localhost:8080/api/auth/register
{
  "username": "testuser",
  "email": "test@example.com",
  "password": "password123"
}
```

#### Browser DevTools
- Monitor WebSocket connections
- View console logs
- Debug JavaScript

## 🔐 Security Features

- **Password Hashing**: BCrypt algorithm with salt
- **JWT Authentication**: Stateless authentication
- **CORS Protection**: Configured for security
- **Input Validation**: Server-side validation
- **SQL Injection Prevention**: JPA/Hibernate parameterized queries
- **XSS Protection**: HTML escaping in frontend
- **File Upload Validation**: Type and size restrictions

## 🎨 UI Features

- **Modern Dark Theme**: Easy on the eyes
- **Gradient Accents**: Beautiful color schemes
- **Smooth Animations**: CSS transitions and keyframes
- **Responsive Layout**: Mobile and desktop support
- **Custom Scrollbars**: Styled for consistency
- **Loading States**: Visual feedback for actions
- **Error Handling**: User-friendly error messages

## 🐛 Troubleshooting

### Database Connection Issues
```
Error: Unable to connect to database
```
**Solution**: 
- Check MySQL is running
- Verify credentials in application.properties
- Ensure database exists: `CREATE DATABASE chatapp_db;`

### WebSocket Connection Failed
```
Error: WebSocket connection failed
```
**Solution**:
- Check if server is running on port 8080
- Verify firewall settings
- Check browser console for errors
- Ensure CORS is properly configured

### File Upload Issues
```
Error: Failed to upload file
```
**Solution**:
- Check `uploads/` directory exists and is writable
- Verify file size is under limit (10MB)
- Check server logs for detailed error

### Port Already in Use
```
Error: Port 8080 is already in use
```
**Solution**:
- Change port in application.properties: `server.port=8081`
- Or kill the process using port 8080

## 📊 Database Schema

### Users Table
- `id` - Primary key
- `username` - Unique username
- `email` - Unique email
- `password` - Encrypted password
- `created_at` - Registration timestamp
- `is_online` - Online status
- `last_seen` - Last activity time
- `profile_picture` - Profile picture URL

### Messages Table
- `id` - Primary key
- `sender_id` - Foreign key to users
- `receiver_id` - Foreign key to users (nullable for groups)
- `room_id` - Group chat identifier
- `content` - Message text
- `timestamp` - Message time
- `file_url` - Uploaded file URL
- `file_name` - Original file name
- `file_type` - FILE or IMAGE
- `message_type` - CHAT, JOIN, LEAVE, TYPING
- `is_read` - Read status

## 🚀 Future Enhancements

- [ ] Group chat functionality
- [ ] Message reactions (emoji)
- [ ] Voice messages
- [ ] Video calling
- [ ] Message search
- [ ] User blocking
- [ ] Message editing/deletion
- [ ] Read receipts
- [ ] Push notifications
- [ ] Dark/Light theme toggle
- [ ] Message encryption
- [ ] User roles and permissions

## 📝 License

This project is open source and available under the MIT License.

## 👥 Contributing

Contributions are welcome! Please feel free to submit a Pull Request.

## 📧 Support

For issues and questions:
- Create an issue on GitHub
- Contact: support@example.com

## 🙏 Acknowledgments

- Spring Framework Team
- STOMP Protocol Specification
- Font Awesome for icons
- All contributors and testers

---

**Built with ❤️ using Spring Boot and WebSocket**
