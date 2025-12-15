package com.chat.listener;

import com.chat.util.DataStore;
import jakarta.servlet.annotation.WebListener;
import jakarta.servlet.http.HttpSessionEvent;
import jakarta.servlet.http.HttpSessionListener;

@WebListener
public class SessionDestroyListener implements HttpSessionListener {

    @Override
    public void sessionCreated(HttpSessionEvent se) {

    }

    @Override
    public void sessionDestroyed(HttpSessionEvent se) {
        Object u = se.getSession().getAttribute("user");
        if (u != null) {
            DataStore.logoutUser(u.toString());
        }
    }
}
