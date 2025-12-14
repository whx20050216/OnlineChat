package com.adplatform.chat.controller;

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
        HttpSession session = request.getSession(false);
        if (session == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        String sessionId = session.getId();
        String username = (String) session.getAttribute("currentUser");
        UserService userService = (UserService) getServletContext().getAttribute("userService");

        // 更新心跳，首次会自动加入用户
        userService.updateHeartbeat(sessionId, username);

        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{}");
    }
}