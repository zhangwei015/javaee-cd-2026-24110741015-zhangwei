package com.drivingschool.filter;

import javax.servlet.*;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * 登录检查过滤器：排在编码过滤器之后。
 * 白名单：登录页、登录提交、静态样式、健康检查页。
 * 其余路径一律要求 session 中存在 loginUser，否则 302 跳回 /login。
 */
public class AuthFilter implements Filter {

    private static final Set<String> WHITE_LIST = new HashSet<String>(Arrays.asList(
            "/login", "/logout", "/health", "/hello", "/index.jsp", "/favicon.ico"
    ));

    @Override
    public void init(FilterConfig filterConfig) {
        // 无需初始化参数
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        String path = req.getRequestURI().substring(req.getContextPath().length());

        boolean allowedPath = WHITE_LIST.contains(path) || path.startsWith("/css/");
        HttpSession session = req.getSession(false);
        Object currentUser = session == null ? null : session.getAttribute("loginUser");

        if (allowedPath || currentUser != null) {
            chain.doFilter(request, response);
            return;
        }
        resp.sendRedirect(req.getContextPath() + "/login?timeout=1");
    }

    @Override
    public void destroy() {
        // 无资源需要释放
    }
}
