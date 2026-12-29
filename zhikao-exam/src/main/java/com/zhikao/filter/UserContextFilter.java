package com.zhikao.filter;

import com.zhikao.entity.User;
import com.zhikao.service.NotificationService;
import com.zhikao.service.impl.NotificationServiceImpl;
import com.zhikao.util.WebUtil;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import java.io.IOException;

/**
 * 用户上下文过滤器：若用户已登录，把未读消息数量与个人信息快照放入 request 域，
 * 供公共头部展示小红点角标与个人菜单。
 */
public class UserContextFilter implements Filter {

    private final NotificationService notificationService = new NotificationServiceImpl();

    @Override
    public void init(FilterConfig filterConfig) {
        // 无需初始化
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        User loginUser = WebUtil.getLoginUser(req);
        if (loginUser != null) {
            try {
                request.setAttribute("unreadCount", notificationService.countUnread(loginUser.getId()));
            } catch (Exception ignored) {
                request.setAttribute("unreadCount", 0);
            }
        }
        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
        // 无需销毁
    }
}
