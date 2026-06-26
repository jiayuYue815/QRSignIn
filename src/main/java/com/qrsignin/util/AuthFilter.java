package com.qrsignin.util;

import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * 认证过滤器 —— 守护管理功能的大门
 *
 * 【过滤器拦截原理】
 * 用户请求 → [AuthFilter检查Session] → 已登录？→ 放行到Servlet
 *                                    → 未登录？→ 重定向到登录页
 *
 * 【Session认证原理】
 * 用户登录成功后，服务器在Session中存入一个标记（如 "admin" 对象）。
 * 之后每次请求，过滤器检查Session中是否有这个标记：
 *   - 有 → 说明已登录，放行
 *   - 无 → 说明未登录，跳转登录页
 *
 * Session是基于Cookie实现的：服务器创建Session后，返回一个JSESSIONID Cookie，
 * 浏览器之后每次请求自动带上这个Cookie，服务器根据Cookie找到对应的Session。
 */
@WebFilter("/*")
public class AuthFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        // 过滤器初始化
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        String uri = httpRequest.getRequestURI();
        String contextPath = httpRequest.getContextPath();

        // ---- 白名单：不需要登录就能访问的路径 ----
        // 1. 登录相关页面和接口
        boolean isLoginAction = uri.equals(contextPath + "/login")
                || uri.equals(contextPath + "/login.jsp");
        // 2. 静态资源（CSS、JS、图片等）
        boolean isStaticResource = uri.contains("/css/")
                || uri.contains("/js/")
                || uri.contains("/images/")
                || uri.endsWith(".css") || uri.endsWith(".js")
                || uri.endsWith(".png") || uri.endsWith(".jpg")
                || uri.endsWith(".ico");
        // 3. 首页（未登录也能看到首页，但功能按钮会引导登录）
        boolean isHomePage = uri.equals(contextPath + "/")
                || uri.equals(contextPath + "/index.jsp");
        // 4. 学生签到页面（学生扫码签到不需要管理员登录！）
        boolean isStudentSign = uri.startsWith(contextPath + "/sign");
        // 5. 根路径
        boolean isRoot = uri.equals(contextPath);

        // 白名单路径直接放行
        if (isLoginAction || isStaticResource || isHomePage || isStudentSign || isRoot) {
            chain.doFilter(request, response);
            return;
        }

        // ---- 检查登录状态 ----
        HttpSession session = httpRequest.getSession(false);
        boolean isLoggedIn = (session != null && session.getAttribute("admin") != null);

        if (isLoggedIn) {
            // 已登录，放行
            chain.doFilter(request, response);
        } else {
            // 未登录，重定向到登录页
            httpResponse.sendRedirect(contextPath + "/login.jsp");
        }
    }

    @Override
    public void destroy() {
        // 过滤器销毁
    }
}
