package com.adplatform.chat.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet("/chatpage")
public class ChatPageServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("currentUser") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        // 设置EL表达式数据
        request.setAttribute("mySessionId", session.getId());
        request.setAttribute("myUsername", session.getAttribute("currentUser"));

        // 转发到聊天页面
        request.getRequestDispatcher("/WEB-INF/jsp/chat.jsp").forward(request, response);
    }
}