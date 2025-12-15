package com.chat.servlet;

import com.chat.util.DataStore;
import com.google.gson.Gson;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@WebServlet("/data")
public class ChatDataServlet extends HttpServlet {
    private final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            resp.setStatus(401);
            return;
        }

        Map<String, Object> out = new HashMap<>();
        out.put("users", DataStore.getOnlineUsers());
        out.put("messages", DataStore.getMessages());

        resp.getWriter().write(gson.toJson(out));
    }
}
