package com.adplatform.chat.service.impl;

import com.adplatform.chat.model.User;
import com.adplatform.chat.service.UserService;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class UserServiceImpl implements UserService {
    private final Map<String, User> onlineUsers = new ConcurrentHashMap<>();

    @Override
    public void addUser(User user) {
        if (user != null && user.getSessionId() != null) {
            onlineUsers.put(user.getSessionId(), user);
            System.out.println("✅ 用户加入: " + user);
        }
    }

    @Override
    public void removeUser(String sessionId) {
        if (sessionId != null) {
            User removed = onlineUsers.remove(sessionId);
            if (removed != null) {
                System.out.println("❌ 用户移除: " + removed);
            }
        }
    }

    @Override
    public void updateHeartbeat(String sessionId, String username) {
        User user = onlineUsers.get(sessionId);

        if (user == null && username != null) {
            // 首次心跳，创建用户并加入
            String displayUsername = (username.trim().isEmpty()) ? "匿名用户" : username.trim();
            user = new User(sessionId, displayUsername);
            addUser(user);

            System.out.println("💓 新用户心跳 - SessionId: " + sessionId + ", Username: " + displayUsername);
        } else if (user != null) {
            // 更新心跳时间
            user.setLastHeartbeatTime(System.currentTimeMillis());

            // 如果传入了新的username且不同，更新用户名
            if (username != null && !username.equals(user.getUsername())) {
                user.setUsername(username);
                System.out.println("🔄 用户名更新: " + sessionId + " -> " + username);
            }

            System.out.println("💓 用户心跳 - " + user);
        }
    }

    @Override
    public List<User> getOnlineUsers() {
        return new ArrayList<>(onlineUsers.values());
    }

    @Override
    public User getUserBySessionId(String sessionId) {
        return onlineUsers.get(sessionId);
    }

    @Override
    public List<User> checkAndRemoveTimeoutUsers(long timeoutMillis) {
        List<User> removedUsers = new ArrayList<>();
        long currentTime = System.currentTimeMillis();

        Iterator<Map.Entry<String, User>> iterator = onlineUsers.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<String, User> entry = iterator.next();
            User user = entry.getValue();
            if (currentTime - user.getLastHeartbeatTime() > timeoutMillis) {
                iterator.remove();
                removedUsers.add(user);
                System.out.println("⏰ 用户超时移除: " + user);
            }
        }

        return removedUsers;
    }
}