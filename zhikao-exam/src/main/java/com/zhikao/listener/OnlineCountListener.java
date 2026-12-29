package com.zhikao.listener;

import com.zhikao.entity.User;
import com.zhikao.util.WebUtil;

import javax.servlet.ServletContext;
import javax.servlet.annotation.WebListener;
import javax.servlet.http.HttpSession;
import javax.servlet.http.HttpSessionAttributeListener;
import javax.servlet.http.HttpSessionBindingEvent;
import javax.servlet.http.HttpSessionEvent;
import javax.servlet.http.HttpSessionListener;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * 在线用户监听器：监听 Session 的创建/销毁以及 loginUser 属性的增删，
 * 用线程安全的 Set 统计当前已登录人数，并写入 ServletContext 供页面展示。
 */
@WebListener
public class OnlineCountListener implements HttpSessionListener, HttpSessionAttributeListener {

    private static final String KEY_ONLINE_IDS = "onlineUserIds";

    @SuppressWarnings("unchecked")
    private Set<Integer> onlineIds(ServletContext context) {
        Object value = context.getAttribute(KEY_ONLINE_IDS);
        if (value == null) {
            synchronized (context) {
                value = context.getAttribute(KEY_ONLINE_IDS);
                if (value == null) {
                    value = Collections.synchronizedSet(new HashSet<Integer>());
                    context.setAttribute(KEY_ONLINE_IDS, value);
                }
            }
        }
        return (Set<Integer>) value;
    }

    private void refresh(ServletContext context) {
        Set<Integer> ids = onlineIds(context);
        synchronized (ids) {
            context.setAttribute("onlineCount", ids.size());
        }
    }

    @Override
    public void attributeAdded(HttpSessionBindingEvent event) {
        if (WebUtil.SESSION_USER.equals(event.getName()) && event.getValue() instanceof User) {
            onlineIds(event.getSession().getServletContext()).add(((User) event.getValue()).getId());
            refresh(event.getSession().getServletContext());
        }
    }

    @Override
    public void attributeRemoved(HttpSessionBindingEvent event) {
        if (WebUtil.SESSION_USER.equals(event.getName()) && event.getValue() instanceof User) {
            onlineIds(event.getSession().getServletContext()).remove(((User) event.getValue()).getId());
            refresh(event.getSession().getServletContext());
        }
    }

    @Override
    public void attributeReplaced(HttpSessionBindingEvent event) {
        if (WebUtil.SESSION_USER.equals(event.getName()) && event.getValue() instanceof User) {
            attributeAdded(event);
        }
    }

    @Override
    public void sessionCreated(HttpSessionEvent se) {
        // 访客会话创建时无需统计
    }

    @Override
    public void sessionDestroyed(HttpSessionEvent se) {
        HttpSession session = se.getSession();
        Object user = session.getAttribute(WebUtil.SESSION_USER);
        if (user instanceof User) {
            onlineIds(session.getServletContext()).remove(((User) user).getId());
            refresh(session.getServletContext());
        }
    }
}
