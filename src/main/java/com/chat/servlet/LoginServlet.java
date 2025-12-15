package com.chat.servlet;

import com.chat.util.DataStore;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("text/html;charset=UTF-8");
        String lastUser = "";
        Cookie[] cookies = req.getCookies();
        if (cookies != null) {
            for (Cookie c : cookies) {
                if ("lastUser".equals(c.getName())) {
                    lastUser = c.getValue();
                    break;
                }
            }
        }

        String html = """
        <!DOCTYPE html>
        <html lang="zh-CN">
        <head>
          <meta charset="UTF-8">
          <title>进入聊天室</title>
          <style>
            body{background:linear-gradient(135deg,#667eea 0%%,#764ba2 100%%);height:100vh;margin:0;display:flex;align-items:center;justify-content:center;font-family:Segoe UI, Arial}
            .card{background:#fff;padding:40px;border-radius:12px;box-shadow:0 10px 25px rgba(0,0,0,0.15);width:360px;text-align:center}
            input{width:100%%;padding:12px;border-radius:6px;border:1px solid #ddd;margin:10px 0;box-sizing:border-box}
            button{width:100%%;padding:12px;border-radius:6px;border:none;background:#764ba2;color:#fff;font-size:16px;cursor:pointer}
            .error{color:#d00;margin-bottom:10px}
          </style>
        </head>
        <body>
        <div class="card">
          <h2>👋 欢迎来到聊天室</h2>
          <form method="post">
            <input name="username" placeholder="请输入你的昵称" value="%s" required autocomplete="off"/>
            <button type="submit">进入聊天室</button>
          </form>
        </div>
        </body>
        </html>
        """.formatted(escapeHtml(lastUser));

        resp.getWriter().write(html);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String username = req.getParameter("username");
        if (username == null || username.trim().isEmpty()) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        boolean success = DataStore.loginUser(username);
        if (!success) {
            resp.setContentType("text/html;charset=UTF-8");
            resp.getWriter().write("<html><body>用户名已存在，请返回并换一个名字。<br/><a href=\"login\">返回</a></body></html>");
            return;
        }

        HttpSession session = req.getSession(true);
        session.setAttribute("user", username);
        session.setMaxInactiveInterval(30 * 60); // 30 分钟

        Cookie cookie = new Cookie("lastUser", username);
        cookie.setMaxAge(60 * 60 * 24);
        resp.addCookie(cookie);

        resp.sendRedirect(req.getContextPath() + "/index");
    }

    private static String escapeHtml(String s) {
        if (s == null) return "";
        return s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;").replace("\"","&quot;");
    }
}
