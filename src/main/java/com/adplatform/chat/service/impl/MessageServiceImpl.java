package com.adplatform.chat.service.impl;

import com.adplatform.chat.model.Message;
import com.adplatform.chat.service.MessageService;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class MessageServiceImpl implements MessageService {
    private final List<Message> messages = new CopyOnWriteArrayList<>();
    private static final int MAX_MESSAGES = 100;

    @Override
    public void sendMessage(Message message) {
        // ✅ 强制确保所有字段不为 null
        if (message.getSenderName() == null || message.getSenderName().trim().isEmpty()) {
            message.setSenderName("未知用户");
            System.err.println("⚠️ 警告：消息senderName为空，已设置为'未知用户'");
        }
        if (message.getText() == null) {
            message.setText("");
            System.err.println("⚠️ 警告：消息text为null，已设置为空字符串");
        }
        if (message.getSenderId() == null) {
            message.setSenderId("");
            System.err.println("⚠️ 警告：消息senderId为null，已设置为空字符串");
        }

        messages.add(message);

        if (messages.size() > MAX_MESSAGES) {
            messages.remove(0);
        }

        System.out.println("📨 消息存储成功: " + message.getSenderName() + ": " + message.getText()
                + " (类型: " + message.getType() + ", 接收者: " + message.getReceiverId() + ")");
    }

    @Override
    public List<Message> getMessagesForUser(String sessionId) {
        List<Message> result = new ArrayList<>();
        for (Message msg : messages) {
            if (msg.isBroadcast()) {
                result.add(msg);
            } else if (msg.getType() == Message.TYPE_PRIVATE) {
                if (sessionId.equals(msg.getSenderId()) || sessionId.equals(msg.getReceiverId())) {
                    result.add(msg);
                }
            } else if (sessionId.equals(msg.getSenderId())) {
                result.add(msg);
            }
        }
        return result;
    }

    @Override
    public void addSystemMessage(String text) {
        Message systemMsg = new Message(
                "SYSTEM",
                "系统",
                null, // 广播
                text,
                Message.TYPE_SYSTEM
        );
        sendMessage(systemMsg);
    }
}