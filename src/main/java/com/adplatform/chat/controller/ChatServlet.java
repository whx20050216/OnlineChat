package com.adplatform.chat.controller;

import com.adplatform.chat.model.Message;
import com.adplatform.chat.model.User;
import com.adplatform.chat.service.MessageService;
import com.adplatform.chat.service.UserService;
import com.google.gson.Gson;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet("/chat")
public class ChatServlet extends HttpServlet {
    private Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // ✅ 使用getSession()确保获取Session
        HttpSession session = request.getSession();
        String sessionId = session.getId();
        MessageService messageService = (MessageService) getServletContext().getAttribute("messageService");

        response.setContentType("application/json;charset=UTF-8");
        String json = gson.toJson(messageService.getMessagesForUser(sessionId));
        response.getWriter().write(json);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // ✅ 使用getSession()确保获取Session
        HttpSession session = request.getSession();
        String sessionId = session.getId();
        String username = (String) session.getAttribute("currentUser");
        String text = request.getParameter("msg");
        String receiverId = request.getParameter("receiverId");

        if (text == null || text.trim().isEmpty()) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        MessageService messageService = (MessageService) getServletContext().getAttribute("messageService");
        UserService userService = (UserService) getServletContext().getAttribute("userService");

        // ✅ 如果username为null，从UserService恢复
        if (username == null) {
            User existingUser = userService.getUserBySessionId(sessionId);
            if (existingUser != null) {
                username = existingUser.getUsername();
                session.setAttribute("currentUser", username);
            } else {
                username = "匿名用户";
            }
        }

        int type = ("all".equals(receiverId) || receiverId == null) ? Message.TYPE_NORMAL : Message.TYPE_PRIVATE;

        Message message = new Message(sessionId, username, receiverId, text.trim(), type);
        messageService.sendMessage(message);

        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{}");
    }
}