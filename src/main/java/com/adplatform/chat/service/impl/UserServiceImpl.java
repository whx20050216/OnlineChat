package com.adplatform.chat.service.impl;

import com.adplatform.chat.model.User;
import com.adplatform.chat.service.UserService;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public class UserServiceImpl implements UserService {
    // 在线用户Map: sessionId -> User
    private final Map<String, User> onlineUsers = new ConcurrentHashMap<>();

    @Override
    public void addUser(User user) {
        onlineUsers.put(user.getSessionId(), user);
    }

    @Override
    public void removeUser(String sessionId) {
        onlineUsers.remove(sessionId);
    }

    @Override
    public void updateHeartbeat(String sessionId, String username) {
        User user = onlineUsers.get(sessionId);
        if (user == null && username != null) {
            // 首次心跳，创建用户并加入
            user = new User(sessionId, username);
            addUser(user);
            System.out.println("用户加入: " + user);
        } else if (user != null) {
            // 更新心跳时间
            user.setLastHeartbeatTime(System.currentTimeMillis());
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
                System.out.println("用户超时移除: " + user);
            }
        }

        return removedUsers;
    }
}