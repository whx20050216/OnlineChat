package com.adplatform.chat.service;

import com.adplatform.chat.model.User;
import java.util.List;

public interface UserService {
    void addUser(User user);
    void removeUser(String sessionId);
    void updateHeartbeat(String sessionId, String username);
    List<User> getOnlineUsers();
    User getUserBySessionId(String sessionId);
    List<User> checkAndRemoveTimeoutUsers(long timeoutMillis);
}