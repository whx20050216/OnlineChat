package com.example.homework5;

import java.io.*;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import jakarta.servlet.http.*;
import jakarta.servlet.annotation.*;

@WebServlet(name = "helloServlet", value = "/chat")
public class HelloServlet extends HttpServlet {

    private static class Message {
        public String senderId;
        public String text;
        Message(String s, String t) { senderId = s; text = t; }
    }

    public void init() {
        getServletContext().setAttribute("messages", new CopyOnWriteArrayList<Message>());
    }

    public void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("application/json;charset=UTF-8");

        List<Message> messages = (List<Message>) getServletContext().getAttribute("messages");

        com.google.gson.Gson gson = new com.google.gson.Gson();
        String json = gson.toJson(messages);
        response.getWriter().write(json);
    }

    public void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("application/json;charset=UTF-8");
        request.setCharacterEncoding("UTF-8");

        String text = request.getParameter("msg");
        if (text != null && !text.trim().isEmpty()) {
            List<Message> messages = (List<Message>) getServletContext().getAttribute("messages");
            messages.add(new Message(request.getSession().getId(), text));
        }

        response.getWriter().write("{}");
    }

    public void destroy() {}
}