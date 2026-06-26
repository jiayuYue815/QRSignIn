package com.qrsignin.servlet;

import com.qrsignin.dao.AdminDao;
import com.qrsignin.dao.AdminDaoImpl;
import com.qrsignin.model.Admin;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * 登录/登出Servlet
 *
 * 【登录认证流程】
 * 1. 用户提交用户名和密码
 * 2. 根据用户名从数据库查询管理员记录
 * 3. 比对密码是否匹配
 * 4. 匹配 → 将管理员信息存入Session，重定向到首页
 * 5. 不匹配 → 返回登录页并提示错误
 *
 * 【Session原理】
 * Session是服务器端的状态保持机制。
 * 每个用户第一次访问时，服务器创建一个HttpSession对象，
 * 并通过JSESSIONID Cookie与浏览器绑定。
 * 之后同一浏览器的请求都能找到同一个Session，
 * 实现了"记住登录状态"的功能。
 */
@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private AdminDao adminDao = new AdminDaoImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // GET请求：判断是登出还是跳转登录页
        String action = request.getParameter("action");

        if ("logout".equals(action)) {
            // 登出：销毁Session
            HttpSession session = request.getSession(false);
            if (session != null) {
                session.invalidate(); // 销毁Session，清除所有属性
            }
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        // 默认跳转登录页
        response.sendRedirect(request.getContextPath() + "/login.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String username = request.getParameter("username");
        String password = request.getParameter("password");

        // 1. 根据用户名查询管理员
        Admin admin = adminDao.selectByUsername(username);

        // 2. 验证用户名和密码
        if (admin != null && admin.getPassword().equals(password)) {
            // 登录成功：将管理员信息存入Session
            HttpSession session = request.getSession(true);
            session.setAttribute("admin", admin);
            // 重定向到首页（防止表单重复提交）
            response.sendRedirect(request.getContextPath() + "/");
        } else {
            // 登录失败：返回登录页并提示
            request.setAttribute("error", "用户名或密码错误");
            request.getRequestDispatcher("/login.jsp").forward(request, response);
        }
    }
}
