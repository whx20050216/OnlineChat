package com.adplatform.chat.model;

import java.io.Serializable;
import java.util.Date;
import java.util.concurrent.atomic.AtomicLong;

public class User implements Serializable {
    private static final long serialVersionUID = 1L;

    private String sessionId = "";
    private String username = "";
    private Date loginTime = new Date();
    private long lastHeartbeatTime = System.currentTimeMillis();

    private static final AtomicLong counter = new AtomicLong(0);
    private String displayId = "";

    public User() {
    }

    public User(String sessionId, String username) {
        this.sessionId = sessionId != null ? sessionId : "";
        this.username = username != null && !username.trim().isEmpty() ? username.trim() : "匿名用户";
        this.loginTime = new Date();
        this.lastHeartbeatTime = System.currentTimeMillis();
        this.displayId = String.format("%08d", counter.incrementAndGet());
    }

    // Getters and Setters
    public String getSessionId() { return sessionId; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId != null ? sessionId : ""; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username != null && !username.trim().isEmpty() ? username.trim() : "匿名用户"; }

    public Date getLoginTime() { return loginTime; }
    public void setLoginTime(Date loginTime) { this.loginTime = loginTime; }

    public long getLastHeartbeatTime() { return lastHeartbeatTime; }
    public void setLastHeartbeatTime(long lastHeartbeatTime) { this.lastHeartbeatTime = lastHeartbeatTime; }

    public String getDisplayId() { return displayId; }

    @Override
    public String toString() {
        return username + "#" + displayId;
    }
}