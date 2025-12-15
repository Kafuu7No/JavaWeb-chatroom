package com.chat.servlet;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;

@WebServlet("/index")
public class ChatPageServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        String currentUser = session == null ? null : (String) session.getAttribute("user");
        if (currentUser == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        resp.setContentType("text/html;charset=UTF-8");
        String ctx = req.getContextPath();
        String escUser = escapeHtml(currentUser);
        String title = escUser + " 的聊天室";

        StringBuilder sb = new StringBuilder();
        sb.append("<!DOCTYPE html>\n");
        sb.append("<html lang=\"zh-CN\">\n");
        sb.append("<head>\n");
        sb.append("  <meta charset=\"UTF-8\">\n");
        sb.append("  <title>").append(escapeHtml(title)).append("</title>\n");
        sb.append("  <link rel=\"stylesheet\" href=\"").append(ctx).append("/static/css/style.css\">\n");
        sb.append("</head>\n");
        sb.append("<body>\n");
        sb.append("<header>\n");
        sb.append("  <div><strong>Java聊天室</strong><span class=\"who\">当前用户: ").append(escUser).append("</span></div>\n");
        sb.append("  <a href=\"").append(ctx).append("/logout\" class=\"logout-btn\">退出</a>\n");
        sb.append("</header>\n");
        sb.append("<div class=\"main-container\">\n");
        sb.append("  <div class=\"sidebar\">\n");
        sb.append("    <div class=\"sidebar-header\">在线用户 (<span id=\"user-count\">0</span>)</div>\n");
        sb.append("    <ul class=\"user-list\" id=\"user-list-ul\"></ul>\n");
        sb.append("  </div>\n");
        sb.append("  <div class=\"chat-area\">\n");
        sb.append("    <div class=\"messages-box\" id=\"msg-box\"></div>\n");
        sb.append("    <div class=\"input-area\">\n");
        sb.append("      <select id=\"target-select\"><option value=\"ALL\">所有人</option></select>\n");
        sb.append("      <input type=\"text\" id=\"msg-input\" placeholder=\"输入消息...\" onkeypress=\"handleEnter(event)\" />\n");
        sb.append("      <button onclick=\"sendMessage()\">发送</button>\n");
        sb.append("    </div>\n");
        sb.append("  </div>\n");
        sb.append("</div>\n");
        sb.append("<script>\n");
        sb.append("  const currentUser = \"").append(escUser).append("\";\n");
        sb.append("  const ctx = \"").append(ctx).append("\";\n");
        sb.append("</script>\n");

        sb.append("<script src=\"").append(ctx).append("/static/js/chat.js\"></script>\n");
        sb.append("</body>\n");
        sb.append("</html>\n");

        resp.getWriter().write(sb.toString());
    }

    private static String escapeHtml(String s) {
        if (s == null) return "";
        return s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;").replace("\"","&quot;");
    }
}
