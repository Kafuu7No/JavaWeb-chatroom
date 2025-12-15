package com.chat.servlet;

import com.chat.entity.Message;
import com.chat.util.DataStore;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

@WebServlet("/chatAction")
public class ChatActionServlet extends HttpServlet {

    private final Gson gson = new GsonBuilder().create();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        req.setCharacterEncoding("UTF-8");

        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            resp.setStatus(401);
            return;
        }
        String currentUser = (String) session.getAttribute("user");

        DataStore.refreshUser(currentUser);

        Set<String> users = DataStore.getOnlineUsers();

        List<Message> allMessages = DataStore.getMessages();
        List<Message> visible = allMessages.stream().filter(m ->
                m.isSystem() ||
                        !m.isPrivate() ||
                        currentUser.equals(m.getSender()) ||
                        currentUser.equals(m.getReceiver())
        ).collect(Collectors.toList());

        Map<String, Object> result = new HashMap<>();
        result.put("count", users.size());
        result.put("users", users);
        result.put("messages", visible);

        resp.getWriter().write(gson.toJson(result));
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        req.setCharacterEncoding("UTF-8");
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            resp.setStatus(401);
            return;
        }
        String sender = (String) session.getAttribute("user");
        String content = req.getParameter("content");
        String receiver = req.getParameter("receiver");

        if (content != null && !content.trim().isEmpty()) {
            boolean isPrivate = receiver != null && !"ALL".equals(receiver);
            Message msg = new Message(sender, isPrivate ? receiver : "ALL", content.trim(), isPrivate, false);
            DataStore.addMessage(msg);
        }
        resp.setStatus(200);
    }
}
