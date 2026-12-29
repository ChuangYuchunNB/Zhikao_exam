package com.zhikao.filter;

import com.zhikao.entity.User;
import com.zhikao.util.JsonUtil;
import com.zhikao.util.WebUtil;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 管理员权限过滤器：普通学生访问 /admin/* 时转发到 403 页面，防止水平/垂直越权。
 */
public class AdminFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) {
        // 无需初始化
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        String path = req.getRequestURI().substring(req.getContextPath().length());
        if ("/admin/login".equals(path)) {
            chain.doFilter(request, response);
            return;
        }
        User loginUser = WebUtil.getLoginUser(req);
        if (loginUser == null) {
            if (WebUtil.isAjax(req)) {
                JsonUtil.write(resp, JsonUtil.fail(401, "请先登录后再操作"));
            } else {
                resp.sendRedirect(req.getContextPath() + "/login");
            }
            return;
        }
        if (!loginUser.isAdmin()) {
            if (WebUtil.isAjax(req)) {
                JsonUtil.write(resp, JsonUtil.fail(403, "没有管理员权限"));
            } else {
                req.getRequestDispatcher("/WEB-INF/views/error/403.jsp").forward(req, resp);
            }
            return;
        }
        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
        // 无需销毁
    }
}
