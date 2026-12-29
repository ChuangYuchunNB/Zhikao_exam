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
 * 登录过滤器：拦截未登录用户访问需要登录的页面与接口。
 * 普通请求重定向到登录页；AJAX 请求返回 401 JSON。
 */
public class LoginFilter implements Filter {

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

        // 管理员登录页本身不需要登录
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
        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
        // 无需销毁
    }
}
