const API_URL = 'http://localhost:8080/api';
const WS_URL = 'http://localhost:8080/ws';

// Global variables
let stompClient = null;
let currentUser = null;
let selectedUser = null;
let users = [];
let typingTimeout = null;

// Check authentication
window.addEventListener('load', () => {
    const token = localStorage.getItem('token');
    const userId = localStorage.getItem('userId');
    const username = localStorage.getItem('username');
    
    if (!token || !userId || !username) {
        window.location.href = '/login.html';
        return;
    }
    
    currentUser = {
        id: parseInt(userId),
        username: username,
        token: token
    };
    
    // Initialize app
    initializeApp();
});

async function initializeApp() {
    // Set current user info
    document.getElementById('currentUsername').textContent = currentUser.username;
    document.getElementById('currentUserAvatar').textContent = getInitials(currentUser.username);
    
    // Connect to WebSocket
    connectWebSocket();
    
    // Load users
    await loadUsers();
    
    // Setup event listeners
    setupEventListeners();
}

// WebSocket connection
function connectWebSocket() {
    const socket = new SockJS(WS_URL);
    stompClient = Stomp.over(socket);
    
    stompClient.connect({}, onConnected, onError);
}

function onConnected() {
    console.log('Connected to WebSocket');
    
    // Subscribe to personal queue
    stompClient.subscribe(`/user/queue/messages`, onMessageReceived);
    
    // Subscribe to typing indicators
    stompClient.subscribe(`/user/queue/typing`, onTypingReceived);
    
    // Subscribe to user status updates
    stompClient.subscribe('/topic/user-status', onUserStatusUpdate);
    
    // Subscribe to public messages
    stompClient.subscribe('/topic/public', onPublicMessage);
    
    // Notify server that user has joined
    stompClient.send("/app/chat.addUser", {}, JSON.stringify({
        senderId: currentUser.id,
        senderUsername: currentUser.username,
        type: 'JOIN'
    }));
}

function onError(error) {
    console.error('WebSocket error:', error);
    setTimeout(connectWebSocket, 5000); // Reconnect after 5 seconds
}

function onMessageReceived(payload) {
    const message = JSON.parse(payload.body);
    
    // Only handle if from selected user or sent by current user
    if (selectedUser && 
        (message.senderId === selectedUser.id || message.receiverId === selectedUser.id)) {
        displayMessage(message);
        scrollToBottom();
    }
}

function onTypingReceived(payload) {
    const message = JSON.parse(payload.body);
    
    if (selectedUser && message.senderId === selectedUser.id) {
        showTypingIndicator(message.senderUsername);
    }
}

function onUserStatusUpdate(payload) {
    const userStatus = JSON.parse(payload.body);
    
    // Update user in list
    const userIndex = users.findIndex(u => u.id === userStatus.userId);
    if (userIndex !== -1) {
        users[userIndex].isOnline = userStatus.isOnline;
        updateUserInList(users[userIndex]);
    }
    
    // Update selected user status
    if (selectedUser && selectedUser.id === userStatus.userId) {
        selectedUser.isOnline = userStatus.isOnline;
        updateChatHeader();
    }
}

function onPublicMessage(payload) {
    const message = JSON.parse(payload.body);
    
    if (message.type === 'JOIN' || message.type === 'LEAVE') {
        console.log(`User ${message.senderUsername} ${message.type === 'JOIN' ? 'joined' : 'left'}`);
        loadUsers(); // Refresh user list
    }
}

// Load users from API
async function loadUsers() {
    try {
        const response = await fetch(`${API_URL}/users/except/${currentUser.id}`, {
            headers: {
                'Authorization': `Bearer ${currentUser.token}`
            }
        });
        
        if (response.ok) {
            users = await response.json();
            displayUsers(users);
        }
    } catch (error) {
        console.error('Error loading users:', error);
    }
}

function displayUsers(userList) {
    const usersListDiv = document.getElementById('usersList');
    usersListDiv.innerHTML = '';
    
    userList.forEach(user => {
        const userItem = createUserItem(user);
        usersListDiv.appendChild(userItem);
    });
}

function createUserItem(user) {
    const userItem = document.createElement('div');
    userItem.className = 'user-item';
    userItem.onclick = () => selectUser(user);
    
    const statusDot = user.isOnline ? 
        '<span class="status-dot"></span>' : 
        '<span class="status-dot offline"></span>';
    
    userItem.innerHTML = `
        <div class="user-item-avatar">
            ${getInitials(user.username)}
            ${statusDot}
        </div>
        <div class="user-item-info">
            <h4>${user.username}</h4>
            <p class="${user.isOnline ? 'online' : ''}">${user.isOnline ? 'Online' : 'Offline'}</p>
        </div>
    `;
    
    return userItem;
}

function updateUserInList(user) {
    const userItems = document.querySelectorAll('.user-item');
    userItems.forEach((item, index) => {
        if (users[index] && users[index].id === user.id) {
            const newItem = createUserItem(user);
            item.replaceWith(newItem);
        }
    });
}

async function selectUser(user) {
    selectedUser = user;
    
    // Update UI
    document.querySelectorAll('.user-item').forEach(item => {
        item.classList.remove('active');
    });
    event.currentTarget.classList.add('active');
    
    // Show chat area
    document.getElementById('welcomeScreen').classList.add('hidden');
    document.getElementById('activeChat').classList.remove('hidden');
    
    // Update chat header
    updateChatHeader();
    
    // Load chat history
    await loadChatHistory();
}

function updateChatHeader() {
    document.getElementById('chatUserAvatar').textContent = getInitials(selectedUser.username);
    document.getElementById('chatUsername').textContent = selectedUser.username;
    
    const statusElement = document.getElementById('chatUserStatus');
    if (selectedUser.isOnline) {
        statusElement.textContent = 'Online';
        statusElement.classList.add('online');
    } else {
        statusElement.textContent = 'Offline';
        statusElement.classList.remove('online');
    }
}

async function loadChatHistory() {
    try {
        const response = await fetch(
            `${API_URL}/messages/chat/${currentUser.id}/${selectedUser.id}`,
            {
                headers: {
                    'Authorization': `Bearer ${currentUser.token}`
                }
            }
        );
        
        if (response.ok) {
            const messages = await response.json();
            displayChatHistory(messages);
        }
    } catch (error) {
        console.error('Error loading chat history:', error);
    }
}

function displayChatHistory(messages) {
    const messagesContainer = document.getElementById('messagesContainer');
    messagesContainer.innerHTML = '';
    
    messages.forEach(message => {
        displayMessage(message);
    });
    
    scrollToBottom();
}

function displayMessage(message) {
    const messagesContainer = document.getElementById('messagesContainer');
    const messageDiv = document.createElement('div');
    
    const isOwn = message.senderId === currentUser.id;
    messageDiv.className = `message ${isOwn ? 'own' : ''}`;
    
    let messageContent = '';
    
    if (message.type === 'IMAGE' && message.fileUrl) {
        messageContent = `
            <div class="message-avatar">${getInitials(message.senderUsername)}</div>
            <div class="message-content">
                <div class="message-sender">${message.senderUsername}</div>
                <img src="${message.fileUrl}" alt="Image" class="message-image" onclick="window.open('${message.fileUrl}', '_blank')">
                <div class="message-time">${formatTime(message.timestamp)}</div>
            </div>
        `;
    } else if (message.type === 'FILE' && message.fileUrl) {
        messageContent = `
            <div class="message-avatar">${getInitials(message.senderUsername)}</div>
            <div class="message-content">
                <div class="message-sender">${message.senderUsername}</div>
                <div class="message-file" onclick="window.open('${message.fileUrl}', '_blank')">
                    <div class="file-icon">📎</div>
                    <div>
                        <div style="font-weight: 600;">${message.fileName || 'File'}</div>
                        <div style="font-size: 12px; color: var(--text-muted);">Click to download</div>
                    </div>
                </div>
                <div class="message-time">${formatTime(message.timestamp)}</div>
            </div>
        `;
    } else {
        messageContent = `
            <div class="message-avatar">${getInitials(message.senderUsername)}</div>
            <div class="message-content">
                <div class="message-sender">${message.senderUsername}</div>
                <div class="message-bubble">${escapeHtml(message.content)}</div>
                <div class="message-time">${formatTime(message.timestamp)}</div>
            </div>
        `;
    }
    
    messageDiv.innerHTML = messageContent;
    messagesContainer.appendChild(messageDiv);
}

function sendMessage() {
    const messageInput = document.getElementById('messageInput');
    const content = messageInput.value.trim();
    
    if (!content || !selectedUser || !stompClient) return;
    
    const chatMessage = {
        senderId: currentUser.id,
        senderUsername: currentUser.username,
        receiverId: selectedUser.id,
        receiverUsername: selectedUser.username,
        content: content,
        type: 'CHAT',
        timestamp: new Date().toISOString()
    };
    
    stompClient.send("/app/chat.sendMessage", {}, JSON.stringify(chatMessage));
    
    messageInput.value = '';
    messageInput.style.height = 'auto';
}

function sendTypingIndicator() {
    if (!selectedUser || !stompClient) return;
    
    const typingMessage = {
        senderId: currentUser.id,
        senderUsername: currentUser.username,
        receiverUsername: selectedUser.username,
        type: 'TYPING'
    };
    
    stompClient.send("/app/chat.typing", {}, JSON.stringify(typingMessage));
}

function showTypingIndicator(username) {
    const messagesContainer = document.getElementById('messagesContainer');
    
    // Remove existing typing indicator
    const existingIndicator = document.querySelector('.typing-indicator-message');
    if (existingIndicator) {
        existingIndicator.remove();
    }
    
    // Add new typing indicator
    const typingDiv = document.createElement('div');
    typingDiv.className = 'message typing-indicator-message';
    typingDiv.innerHTML = `
        <div class="message-avatar">${getInitials(username)}</div>
        <div class="message-content">
            <div class="message-bubble">
                <span class="typing-indicator">${username} is typing...</span>
            </div>
        </div>
    `;
    
    messagesContainer.appendChild(typingDiv);
    scrollToBottom();
    
    // Remove after 3 seconds
    setTimeout(() => {
        const indicator = document.querySelector('.typing-indicator-message');
        if (indicator) {
            indicator.remove();
        }
    }, 3000);
}

async function uploadFile(file, type) {
    if (!selectedUser) return;
    
    const formData = new FormData();
    formData.append('file', file);
    formData.append('senderId', currentUser.id);
    formData.append('receiverId', selectedUser.id);
    
    try {
        const response = await fetch(`${API_URL}/messages/upload`, {
            method: 'POST',
            headers: {
                'Authorization': `Bearer ${currentUser.token}`
            },
            body: formData
        });
        
        if (response.ok) {
            const data = await response.json();
            
            const chatMessage = {
                senderId: currentUser.id,
                senderUsername: currentUser.username,
                receiverId: selectedUser.id,
                receiverUsername: selectedUser.username,
                content: data.message,
                fileUrl: data.fileUrl,
                fileName: data.fileName,
                fileType: data.fileType,
                type: data.fileType,
                timestamp: new Date().toISOString()
            };
            
            stompClient.send("/app/chat.sendMessage", {}, JSON.stringify(chatMessage));
        } else {
            alert('Failed to upload file');
        }
    } catch (error) {
        console.error('Upload error:', error);
        alert('Error uploading file');
    }
}

function setupEventListeners() {
    // Message input
    const messageInput = document.getElementById('messageInput');
    messageInput.addEventListener('keypress', (e) => {
        if (e.key === 'Enter' && !e.shiftKey) {
            e.preventDefault();
            sendMessage();
        } else {
            // Send typing indicator
            if (typingTimeout) {
                clearTimeout(typingTimeout);
            }
            sendTypingIndicator();
            typingTimeout = setTimeout(() => {}, 1000);
        }
    });
    
    // Auto-resize textarea
    messageInput.addEventListener('input', function() {
        this.style.height = 'auto';
        this.style.height = (this.scrollHeight) + 'px';
    });
    
    // Send button
    document.getElementById('sendBtn').addEventListener('click', sendMessage);
    
    // File attachment
    document.getElementById('attachFileBtn').addEventListener('click', () => {
        document.getElementById('fileInput').click();
    });
    
    document.getElementById('fileInput').addEventListener('change', (e) => {
        const file = e.target.files[0];
        if (file) {
            uploadFile(file, 'FILE');
        }
        e.target.value = '';
    });
    
    // Image attachment
    document.getElementById('attachImageBtn').addEventListener('click', () => {
        document.getElementById('imageInput').click();
    });
    
    document.getElementById('imageInput').addEventListener('change', (e) => {
        const file = e.target.files[0];
        if (file) {
            uploadFile(file, 'IMAGE');
        }
        e.target.value = '';
    });
    
    // Search users
    document.getElementById('searchUsers').addEventListener('input', (e) => {
        const searchTerm = e.target.value.toLowerCase();
        const filteredUsers = users.filter(user => 
            user.username.toLowerCase().includes(searchTerm)
        );
        displayUsers(filteredUsers);
    });
    
    // Scroll to bottom button
    const scrollBtn = document.getElementById('scrollToBottom');
    const messagesContainer = document.getElementById('messagesContainer');
    
    messagesContainer.addEventListener('scroll', () => {
        if (messagesContainer.scrollHeight - messagesContainer.scrollTop > messagesContainer.clientHeight + 100) {
            scrollBtn.classList.add('show');
        } else {
            scrollBtn.classList.remove('show');
        }
    });
    
    scrollBtn.addEventListener('click', () => {
        scrollToBottom();
    });
}

function scrollToBottom() {
    const messagesContainer = document.getElementById('messagesContainer');
    messagesContainer.scrollTop = messagesContainer.scrollHeight;
}

function logout() {
    // Notify server
    if (stompClient && currentUser) {
        stompClient.send("/app/chat.status", {}, JSON.stringify({
            userId: currentUser.id,
            isOnline: false
        }));
        
        stompClient.disconnect();
    }
    
    // Clear local storage
    localStorage.clear();
    
    // Redirect to login
    window.location.href = '/login.html';
}

// Utility functions
function getInitials(name) {
    return name.charAt(0).toUpperCase();
}

function formatTime(timestamp) {
    if (!timestamp) return '';
    
    const date = new Date(timestamp);
    const now = new Date();
    const diff = now - date;
    
    // If today
    if (diff < 86400000 && now.getDate() === date.getDate()) {
        return date.toLocaleTimeString('en-US', { hour: '2-digit', minute: '2-digit' });
    }
    
    // If this year
    if (now.getFullYear() === date.getFullYear()) {
        return date.toLocaleDateString('en-US', { month: 'short', day: 'numeric' }) + 
               ' ' + date.toLocaleTimeString('en-US', { hour: '2-digit', minute: '2-digit' });
    }
    
    // Full date
    return date.toLocaleDateString('en-US', { year: 'numeric', month: 'short', day: 'numeric' });
}

function escapeHtml(text) {
    const map = {
        '&': '&amp;',
        '<': '&lt;',
        '>': '&gt;',
        '"': '&quot;',
        "'": '&#039;'
    };
    return text.replace(/[&<>"']/g, m => map[m]);
}

// Handle page unload
window.addEventListener('beforeunload', () => {
    if (stompClient && currentUser) {
        stompClient.send("/app/chat.status", {}, JSON.stringify({
            userId: currentUser.id,
            isOnline: false
        }));
    }
});
