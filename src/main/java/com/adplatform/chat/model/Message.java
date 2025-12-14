package com.adplatform.chat.model;

import java.io.Serializable;
import java.util.Date;

public class Message implements Serializable {
    private static final long serialVersionUID = 1L;

    // ✅ 消息类型常量
    public static final int TYPE_NORMAL = 0;
    public static final int TYPE_SYSTEM = 1;  // 系统消息
    public static final int TYPE_PRIVATE = 2;

    private String senderId = "";
    private String senderName = "";
    private String receiverId = "";
    private String text = "";
    private Date timestamp = new Date();
    private int type = TYPE_NORMAL;

    public Message() { }

    public Message(String senderId, String senderName, String receiverId, String text, int type) {
        this.senderId = senderId != null ? senderId : "";
        this.senderName = senderName != null && !senderName.trim().isEmpty() ? senderName.trim() : "匿名用户";
        this.receiverId = receiverId;
        this.text = text != null ? text : "";
        this.type = type;
        this.timestamp = new Date();
    }

    // Getters and Setters
    public String getSenderId() { return senderId; }
    public void setSenderId(String senderId) { this.senderId = senderId != null ? senderId : ""; }

    public String getSenderName() { return senderName; }
    public void setSenderName(String senderName) { this.senderName = senderName != null && !senderName.trim().isEmpty() ? senderName.trim() : "匿名用户"; }

    public String getReceiverId() { return receiverId; }
    public void setReceiverId(String receiverId) { this.receiverId = receiverId; }

    public String getText() { return text; }
    public void setText(String text) { this.text = text != null ? text : ""; }

    public Date getTimestamp() { return timestamp; }
    public void setTimestamp(Date timestamp) { this.timestamp = timestamp; }

    public int getType() { return type; }
    public void setType(int type) { this.type = type; }

    public boolean isBroadcast() {
        return receiverId == null || "all".equals(receiverId) || receiverId.isEmpty();
    }
}