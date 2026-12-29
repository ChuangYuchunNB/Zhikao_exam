package com.zhikao.filter;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import java.io.IOException;

/**
 * 全局编码过滤器：统一请求与响应编码为 UTF-8，解决中文乱码问题。
 * 静态资源（/static）直接放行，避免容器按字符集转码静态文件导致中文内容损坏。
 */
public class EncodingFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) {
        // 无需初始化
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        if (request instanceof HttpServletRequest) {
            String path = ((HttpServletRequest) request).getServletPath();
            if (path != null && path.startsWith("/static/")) {
                chain.doFilter(request, response);
                return;
            }
        }
        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");
        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
        // 无需销毁
    }
}
