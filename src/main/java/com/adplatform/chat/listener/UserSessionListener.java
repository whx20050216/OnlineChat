package com.adplatform.chat.listener;

import com.adplatform.chat.service.MessageService;
import com.adplatform.chat.service.UserService;
import jakarta.servlet.annotation.WebListener;
import jakarta.servlet.http.HttpSessionEvent;
import jakarta.servlet.http.HttpSessionListener;

@WebListener
public class UserSessionListener implements HttpSessionListener {

    @Override
    public void sessionCreated(HttpSessionEvent se) {
        // 首次心跳时自动加入，此处不处理
    }

    @Override
    public void sessionDestroyed(HttpSessionEvent se) {
        String sessionId = se.getSession().getId();
        String username = (String) se.getSession().getAttribute("currentUser");

        UserService userService = (UserService) se.getSession().getServletContext().getAttribute("userService");
        MessageService messageService = (MessageService) se.getSession().getServletContext().getAttribute("messageService");

        if (userService != null) {
            userService.removeUser(sessionId);
        }

        // ✅ 发送离开提示（正常退出或Session失效）
        if (messageService != null && username != null) {
            messageService.addSystemMessage(username + "离开了聊天室");
            System.out.println("👋 系统消息: " + username + "离开了聊天室（Session销毁）");
        }

        System.out.println("Session销毁: " + sessionId);
    }
}