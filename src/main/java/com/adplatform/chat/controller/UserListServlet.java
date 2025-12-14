package com.adplatform.chat.controller;

import com.adplatform.chat.model.User;
import com.adplatform.chat.service.UserService;
import com.google.gson.Gson;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.List;

@WebServlet("/users")
public class UserListServlet extends HttpServlet {
    private Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        UserService userService = (UserService) getServletContext().getAttribute("userService");
        List<User> users = userService.getOnlineUsers();

        response.setContentType("application/json;charset=UTF-8");
        String json = gson.toJson(users);
        response.getWriter().write(json);
    }
}