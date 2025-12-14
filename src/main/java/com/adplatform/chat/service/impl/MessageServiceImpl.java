package com.adplatform.chat.service.impl;

import com.adplatform.chat.model.Message;
import com.adplatform.chat.service.MessageService;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class MessageServiceImpl implements MessageService {
    // 消息列表：线程安全
    private final List<Message> messages = new CopyOnWriteArrayList<>();
    private static final int MAX_MESSAGES = 100; // 最大保留消息数

    @Override
    public void sendMessage(Message message) {
        messages.add(message);
        // 限制消息数量
        if (messages.size() > MAX_MESSAGES) {
            messages.remove(0);
        }
    }

    @Override
    public List<Message> getMessagesForUser(String sessionId) {
        List<Message> result = new ArrayList<>();
        for (Message msg : messages) {
            // 广播消息：所有人可见
            if (msg.isBroadcast()) {
                result.add(msg);
            }
            // 私聊消息：仅发送者和接收者可见
            else if (msg.getType() == Message.TYPE_PRIVATE) {
                if (sessionId.equals(msg.getSenderId()) || sessionId.equals(msg.getReceiverId())) {
                    result.add(msg);
                }
            }
            // 自己发送的消息
            else if (sessionId.equals(msg.getSenderId())) {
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