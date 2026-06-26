package com.qrsignin.servlet;

import com.google.gson.Gson;
import com.qrsignin.model.Result;
import com.qrsignin.model.SignInSession;
import com.qrsignin.service.SignInService;
import com.qrsignin.util.WebUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;

/**
 * 学生签到Servlet - 学生端
 *
 * 【核心签到流程】
 * 1. 学生扫描二维码 → 浏览器打开 URL: /sign?token=xxxx
 * 2. Servlet接收到GET请求 → 展示签到页面（输入学号）
 * 3. 学生输入学号提交 → POST请求
 * 4. Servlet调用Service.signIn() → 完成签到逻辑
 * 5. 返回签到结果
 */
@WebServlet("/sign")
public class StudentSignInServlet extends HttpServlet {

    private final SignInService service = new SignInService();
    private final Gson gson = new Gson();

    /**
     * GET: 展示签到页面
     * 学生扫码后，浏览器发起GET请求，携带token参数。
     * Servlet根据token找到对应的签到会话，展示签到表单。
     */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String token = req.getParameter("token");

        if (token == null || token.isEmpty()) {
            req.setAttribute("error", "签到链接无效，缺少token参数");
            req.getRequestDispatcher("/pages/sign-error.jsp").forward(req, resp);
            return;
        }

        SignInSession session = service.getSessionByToken(token);
        if (session == null) {
            req.setAttribute("error", "签到链接无效或已过期");
            req.getRequestDispatcher("/pages/sign-error.jsp").forward(req, resp);
            return;
        }

        // 将签到会话信息传递给页面
        req.setAttribute("session", session);
        req.setAttribute("token", token);

        if (session.isInProgress()) {
            // 签到进行中 → 展示签到表单
            req.getRequestDispatcher("/pages/sign-in.jsp").forward(req, resp);
        } else if (session.isEnded()) {
            // 签到已结束
            req.setAttribute("error", "签到已结束");
            req.getRequestDispatcher("/pages/sign-error.jsp").forward(req, resp);
        } else {
            // 签到尚未开始
            req.setAttribute("error", "签到尚未开始，请等待教师开启签到");
            req.getRequestDispatcher("/pages/sign-error.jsp").forward(req, resp);
        }
    }

    /**
     * POST: 提交签到
     * 学生在签到页面输入学号后，提交到此接口。
     */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");

        String token = req.getParameter("token");
        String studentNo = req.getParameter("studentNo");
        String ipAddress = WebUtil.getClientIp(req);

        // 调用Service层的签到方法（包含完整的业务校验）
        Result<String> result = service.signIn(token, studentNo, ipAddress);

        PrintWriter out = resp.getWriter();
        out.print(gson.toJson(result));
        out.flush();
    }
}
