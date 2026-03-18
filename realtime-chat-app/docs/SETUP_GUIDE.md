# 📖 Setup Guide - Real-Time Chat Application

This guide will walk you through setting up the Real-Time Chat Application step by step.

## Table of Contents
1. [System Requirements](#system-requirements)
2. [Install Prerequisites](#install-prerequisites)
3. [Database Setup](#database-setup)
4. [Application Configuration](#application-configuration)
5. [Building the Application](#building-the-application)
6. [Running the Application](#running-the-application)
7. [First-Time Usage](#first-time-usage)
8. [Common Issues](#common-issues)

---

## System Requirements

### Minimum Requirements
- **CPU**: Dual-core processor
- **RAM**: 4 GB
- **Disk Space**: 500 MB free space
- **OS**: Windows 10, macOS 10.14+, or Linux (Ubuntu 18.04+)

### Software Requirements
- Java JDK 17 or higher
- MySQL Server 8.0 or higher
- Maven 3.6 or higher
- Modern web browser (Chrome, Firefox, Safari, Edge)

---

## Install Prerequisites

### 1. Install Java JDK 17

#### Windows
1. Download JDK 17 from [Oracle](https://www.oracle.com/java/technologies/downloads/) or [OpenJDK](https://adoptium.net/)
2. Run the installer
3. Set JAVA_HOME environment variable:
   - Right-click "This PC" → Properties → Advanced system settings
   - Environment Variables → New (System variables)
   - Variable name: `JAVA_HOME`
   - Variable value: `C:\Program Files\Java\jdk-17`
4. Add to PATH: `%JAVA_HOME%\bin`
5. Verify installation:
   ```cmd
   java -version
   ```

#### macOS
Using Homebrew:
```bash
brew install openjdk@17
```

Verify installation:
```bash
java -version
```

#### Linux (Ubuntu/Debian)
```bash
sudo apt update
sudo apt install openjdk-17-jdk
java -version
```

### 2. Install MySQL Server 8.0

#### Windows
1. Download MySQL Installer from [MySQL Downloads](https://dev.mysql.com/downloads/installer/)
2. Run installer and select "Developer Default"
3. Set root password during installation
4. Complete installation and start MySQL service

#### macOS
Using Homebrew:
```bash
brew install mysql@8.0
brew services start mysql@8.0
mysql_secure_installation
```

#### Linux (Ubuntu/Debian)
```bash
sudo apt update
sudo apt install mysql-server
sudo systemctl start mysql
sudo mysql_secure_installation
```

### 3. Install Maven

#### Windows
1. Download Maven from [Apache Maven](https://maven.apache.org/download.cgi)
2. Extract to `C:\Program Files\Apache\maven`
3. Add to PATH: `C:\Program Files\Apache\maven\bin`
4. Verify:
   ```cmd
   mvn -version
   ```

#### macOS
```bash
brew install maven
mvn -version
```

#### Linux
```bash
sudo apt install maven
mvn -version
```

---

## Database Setup

### 1. Access MySQL

Open MySQL command line:

**Windows/Linux:**
```bash
mysql -u root -p
```

**macOS:**
```bash
mysql.server start
mysql -u root -p
```

Enter your root password when prompted.

### 2. Create Database and Tables

#### Option 1: Using SQL File
Exit MySQL and run:
```bash
mysql -u root -p < database/schema.sql
```

#### Option 2: Manual Execution
In MySQL console:

```sql
-- Create database
CREATE DATABASE IF NOT EXISTS chatapp_db;
USE chatapp_db;

-- Create users table
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    is_online BOOLEAN DEFAULT FALSE,
    last_seen TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    profile_picture VARCHAR(500),
    INDEX idx_username (username),
    INDEX idx_email (email),
    INDEX idx_is_online (is_online)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Create messages table
CREATE TABLE IF NOT EXISTS messages (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    sender_id BIGINT NOT NULL,
    receiver_id BIGINT,
    room_id VARCHAR(100),
    content TEXT,
    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    file_url VARCHAR(500),
    file_name VARCHAR(255),
    file_type VARCHAR(50),
    message_type VARCHAR(20) DEFAULT 'CHAT',
    is_read BOOLEAN DEFAULT FALSE,
    INDEX idx_sender_id (sender_id),
    INDEX idx_receiver_id (receiver_id),
    INDEX idx_room_id (room_id),
    INDEX idx_timestamp (timestamp),
    FOREIGN KEY (sender_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (receiver_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```

### 3. Verify Database Creation

```sql
SHOW DATABASES;
USE chatapp_db;
SHOW TABLES;
DESCRIBE users;
DESCRIBE messages;
```

You should see both tables listed.

### 4. Create MySQL User (Recommended for Production)

```sql
CREATE USER 'chatapp_user'@'localhost' IDENTIFIED BY 'strong_password_here';
GRANT ALL PRIVILEGES ON chatapp_db.* TO 'chatapp_user'@'localhost';
FLUSH PRIVILEGES;
```

---

## Application Configuration

### 1. Navigate to Project Directory
```bash
cd realtime-chat-app
```

### 2. Edit Configuration File

Open `src/main/resources/application.properties` in a text editor.

### 3. Update Database Credentials

**If using root user:**
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/chatapp_db?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=YOUR_ROOT_PASSWORD
```

**If using custom user:**
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/chatapp_db?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC
spring.datasource.username=chatapp_user
spring.datasource.password=strong_password_here
```

### 4. Configure JWT Secret (Important for Security)

Generate a strong secret key (at least 256 bits):

```properties
jwt.secret=YourVeryLongAndSecureSecretKeyThatIsAtLeast256BitsLongForSecurityPurposes
```

**Generate random secret (Linux/macOS):**
```bash
openssl rand -base64 64
```

### 5. Adjust File Upload Settings (Optional)

```properties
spring.servlet.multipart.max-file-size=10MB
spring.servlet.multipart.max-request-size=10MB
file.upload-dir=uploads
```

### 6. Change Server Port (Optional)

If port 8080 is already in use:
```properties
server.port=8081
```

---

## Building the Application

### 1. Clean Previous Builds (if any)
```bash
mvn clean
```

### 2. Download Dependencies and Build
```bash
mvn install
```

This process will:
- Download all required dependencies
- Compile Java source code
- Run tests
- Package application as JAR file

**Expected output:**
```
[INFO] BUILD SUCCESS
[INFO] Total time: 2.5 min
```

### 3. Verify Build

Check that the JAR file was created:
```bash
ls -l target/realtime-chat-1.0.0.jar
```

---

## Running the Application

### Method 1: Using Maven (Development)

```bash
mvn spring-boot:run
```

### Method 2: Using JAR File (Production)

```bash
java -jar target/realtime-chat-1.0.0.jar
```

### Method 3: Using IDE

1. **IntelliJ IDEA:**
   - Open project
   - Navigate to `src/main/java/com/chatapp/RealtimeChatApplication.java`
   - Right-click → Run 'RealtimeChatApplication'

2. **Eclipse:**
   - Import as Maven project
   - Right-click on project → Run As → Spring Boot App

3. **VS Code:**
   - Install Spring Boot Extension Pack
   - Open project
   - Press F5 or use "Run" → "Start Debugging"

### Verify Application Started

Look for this in console output:
```
Started RealtimeChatApplication in X seconds
```

Application is now running on: **http://localhost:8080**

---

## First-Time Usage

### 1. Open Application

Open your web browser and go to:
```
http://localhost:8080/register.html
```

### 2. Register First User

Fill in the registration form:
- **Username**: alice (minimum 3 characters)
- **Email**: alice@example.com
- **Password**: password123 (minimum 6 characters)

Click "Create Account"

### 3. Login

You'll be redirected to the login page. Enter your credentials:
- **Username**: alice
- **Password**: password123

Click "Sign In"

### 4. Test with Multiple Users

**Open a new browser window/tab in Incognito/Private mode:**

1. Go to: `http://localhost:8080/register.html`
2. Register another user:
   - Username: bob
   - Email: bob@example.com
   - Password: password123
3. Login as bob

### 5. Start Chatting

- In Alice's window, click on "bob" in the user list
- Type a message and press Enter or click Send
- Watch the message appear instantly in Bob's window!

### 6. Test Features

**File Sharing:**
- Click the paperclip icon
- Select a document/PDF
- File will be sent and displayed with download option

**Image Sharing:**
- Click the image icon
- Select a photo
- Image will display inline in the chat

**Typing Indicator:**
- Start typing in one window
- See "typing..." indicator in the other window

**Online Status:**
- Close one browser window
- See the user's status change to "Offline" in the other window

---

## Common Issues

### Issue 1: "Port 8080 is already in use"

**Solution:**
```properties
# In application.properties, change:
server.port=8081
```

Then access at: `http://localhost:8081`

### Issue 2: "Unable to connect to database"

**Causes & Solutions:**

1. **MySQL not running:**
   ```bash
   # Windows
   net start MySQL80
   
   # macOS
   brew services start mysql
   
   # Linux
   sudo systemctl start mysql
   ```

2. **Wrong credentials:**
   - Verify username and password in `application.properties`
   - Test connection:
     ```bash
     mysql -u root -p
     ```

3. **Database doesn't exist:**
   ```sql
   CREATE DATABASE chatapp_db;
   ```

### Issue 3: "ClassNotFoundException" or Maven Build Fails

**Solution:**
```bash
# Clear Maven cache and rebuild
mvn clean
rm -rf ~/.m2/repository
mvn install
```

### Issue 4: WebSocket Connection Fails

**Check:**
1. Server is running
2. No firewall blocking port 8080
3. Browser console for errors (F12)

**Solution:**
- Ensure application.properties has:
  ```properties
  spring.websocket.allowed-origins=*
  ```

### Issue 5: File Upload Fails

**Check:**
1. `uploads/` directory exists
2. Directory has write permissions

**Solution:**
```bash
# Linux/macOS
mkdir uploads
chmod 755 uploads

# Windows
mkdir uploads
```

### Issue 6: JWT Token Errors

**Ensure:**
- `jwt.secret` is at least 256 bits (32 characters)
- Secret doesn't contain special characters that need escaping

### Issue 7: CSS/JavaScript Not Loading

**Check:**
1. Files exist in `src/main/resources/static/`
2. Rebuild application:
   ```bash
   mvn clean install
   ```
3. Clear browser cache (Ctrl+F5)

---

## Next Steps

✅ Application is running successfully!

**Now you can:**
1. Customize the UI in `static/css/style.css`
2. Add more features to the backend
3. Configure for production deployment
4. Set up HTTPS/SSL
5. Add monitoring and logging
6. Deploy to cloud (AWS, Azure, Heroku)

---

## Getting Help

If you encounter issues not covered here:

1. Check application logs for error messages
2. Review the main README.md
3. Check database logs: `sudo tail -f /var/log/mysql/error.log`
4. Enable debug logging in `application.properties`:
   ```properties
   logging.level.com.chatapp=DEBUG
   logging.level.org.springframework.web=DEBUG
   ```

---

**Happy Chatting! 💬**
