package com.adplatform.chat.model;

import java.io.Serializable;
import java.util.Date;

public class Message implements Serializable {
    private static final long serialVersionUID = 1L;

    // 消息类型常量
    public static final int TYPE_NORMAL = 0;
    public static final int TYPE_SYSTEM = 1;
    public static final int TYPE_PRIVATE = 2;

    private String senderId;
    private String senderName;
    private String receiverId; // null或"all"表示广播
    private String text;
    private Date timestamp;
    private int type;

    public Message() { }

    public Message(String senderId, String senderName, String receiverId, String text, int type) {
        this.senderId = senderId;
        this.senderName = senderName;
        this.receiverId = receiverId;
        this.text = text;
        this.timestamp = new Date();
        this.type = type;
    }

    // Getters and Setters
    public String getSenderId() { return senderId; }
    public void setSenderId(String senderId) { this.senderId = senderId; }

    public String getSenderName() { return senderName; }
    public void setSenderName(String senderName) { this.senderName = senderName; }

    public String getReceiverId() { return receiverId; }
    public void setReceiverId(String receiverId) { this.receiverId = receiverId; }

    public String getText() { return text; }
    public void setText(String text) { this.text = text; }

    public Date getTimestamp() { return timestamp; }
    public void setTimestamp(Date timestamp) { this.timestamp = timestamp; }

    public int getType() { return type; }
    public void setType(int type) { this.type = type; }

    // 判断是否为广播消息
    public boolean isBroadcast() {
        return receiverId == null || "all".equals(receiverId);
    }
}