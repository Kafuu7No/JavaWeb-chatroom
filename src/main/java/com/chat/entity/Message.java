package com.chat.entity;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Message {
    private String sender;      // 发送者
    private String receiver;    // 接收者 (null 或 "ALL" 代表群发)
    private String content;     // 内容
    private String time;        // 时间字符串
    private boolean isPrivate;  // 是否私聊
    private boolean isSystem;   // 是否系统消息（进入/退出提示）

    public Message(String sender, String receiver, String content, boolean isPrivate, boolean isSystem) {
        this.sender = sender;
        this.receiver = receiver;
        this.content = content;
        this.isPrivate = isPrivate;
        this.isSystem = isSystem;
        this.time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
    }

    // Getter methods
    public String getSender() { return sender; }
    public String getReceiver() { return receiver; }
    public String getContent() { return content; }
    public String getTime() { return time; }
    public boolean isPrivate() { return isPrivate; }
    public boolean isSystem() { return isSystem; }
}
