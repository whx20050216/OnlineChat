package com.adplatform.chat.service;

import com.adplatform.chat.model.Message;
import java.util.List;

public interface MessageService {
    void sendMessage(Message message);
    List<Message> getMessagesForUser(String sessionId);
    void addSystemMessage(String text);
}