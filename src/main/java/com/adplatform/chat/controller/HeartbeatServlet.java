package com.adplatform.chat.controller;

import com.adplatform.chat.model.User;
import com.adplatform.chat.service.MessageService;
import com.adplatform.chat.service.UserService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet("/heartbeat")
public class HeartbeatServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        String sessionId = session.getId();
        String username = (String) session.getAttribute("currentUser");
        UserService userService = (UserService) getServletContext().getAttribute("userService");
        MessageService messageService = (MessageService) getServletContext().getAttribute("messageService");

        // ✅ 检查是否是新用户（在update之前检查）
        boolean isNewUser = (userService.getUserBySessionId(sessionId) == null);

        // 如果username为null，尝试从UserService恢复
        if (username == null) {
            User existingUser = userService.getUserBySessionId(sessionId);
            if (existingUser != null) {
                username = existingUser.getUsername();
                session.setAttribute("currentUser", username);
            }
        }

        // 确保用户名不为null
        String displayUsername = (username == null) ? "匿名用户" : username;

        // 更新心跳
        userService.updateHeartbeat(sessionId, displayUsername);

        // ✅ 如果是新用户且用户名有效，发送加入提示
        if (isNewUser && displayUsername != null && !"匿名用户".equals(displayUsername)) {
            messageService.addSystemMessage(displayUsername + "加入了聊天室");
            System.out.println("🎉 系统消息: " + displayUsername + "加入了聊天室");
        }

        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{}");
    }
}