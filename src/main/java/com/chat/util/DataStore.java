package com.chat.util;

import com.chat.entity.Message;

import java.util.List;
import java.util.Set;
import java.util.ArrayList;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;
import java.util.stream.Collectors;

public class DataStore {

    private static final List<Message> MESSAGE_HISTORY = new CopyOnWriteArrayList<>();
    private static final Set<String> ONLINE_USERS = new CopyOnWriteArraySet<>();
    private static final ConcurrentHashMap<String, Long> LAST_ACTIVE = new ConcurrentHashMap<>();
    private static final long INACTIVE_TIMEOUT_MS = 15_000L; // 15秒，演示时用，真实可调成 30*60*1000

    public static void addMessage(Message msg) {
        MESSAGE_HISTORY.add(msg);
        if (MESSAGE_HISTORY.size() > 500) { // 保留最近 500 条
            MESSAGE_HISTORY.remove(0);
        }
    }

    public static List<Message> getMessages() {
        return MESSAGE_HISTORY;
    }

    public static synchronized boolean loginUser(String username) {
        if (username == null || username.isBlank()) return false;
        if (ONLINE_USERS.contains(username)) {
            return false;
        }
        ONLINE_USERS.add(username);
        refreshUser(username); // 记录活跃时间
        addSystemMessage(username + " 进入了聊天室");
        return true;
    }

    public static synchronized void logoutUser(String username) {
        if (username == null) return;
        boolean existed = ONLINE_USERS.remove(username);
        LAST_ACTIVE.remove(username);
        if (existed) {
            addSystemMessage(username + " 退出了聊天室");
        }
    }

    public static void refreshUser(String username) {
        if (username == null) return;
        ONLINE_USERS.add(username);
        LAST_ACTIVE.put(username, System.currentTimeMillis());
    }

    public static synchronized Set<String> getOnlineUsers() {
        cleanInactiveUsers();
        return ONLINE_USERS;
    }

    private static void cleanInactiveUsers() {
        long now = System.currentTimeMillis();
        List<String> toRemove = new ArrayList<>();
        for (Map.Entry<String, Long> e : LAST_ACTIVE.entrySet()) {
            String user = e.getKey();
            Long last = e.getValue();
            if (last == null) continue;
            if (now - last > INACTIVE_TIMEOUT_MS) {
                toRemove.add(user);
            }
        }
        for (String u : toRemove) {
            LAST_ACTIVE.remove(u);
            boolean removed = ONLINE_USERS.remove(u);
            if (removed) {
                addSystemMessage(u + " 因长时间无响应被视为离线");
            }
        }
    }

    private static void addSystemMessage(String content) {
        MESSAGE_HISTORY.add(new Message("SYSTEM", null, content, false, true));
        if (MESSAGE_HISTORY.size() > 500) {
            MESSAGE_HISTORY.remove(0);
        }
    }
}
