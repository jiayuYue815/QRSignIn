package com.qrsignin.servlet;

import com.qrsignin.model.Result;
import com.qrsignin.model.SignInSession;
import com.qrsignin.model.Student;
import com.qrsignin.service.SignInService;
import com.qrsignin.util.QRCodeUtil;
import com.qrsignin.util.WebUtil;
import com.google.gson.Gson;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 签到管理Servlet - 教师端
 *
 * 负责：创建签到、开始签到、生成二维码、结束签到、查看统计
 */
@WebServlet("/admin/signin/*")
public class SignInAdminServlet extends HttpServlet {

    private final SignInService service = new SignInService();
    private final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String pathInfo = req.getPathInfo();
        if (pathInfo == null || "/".equals(pathInfo) || "/list".equals(pathInfo)) {
            // 签到管理首页
            showAdminPage(req, resp);
        } else if ("/qrcode".equals(pathInfo)) {
            // 生成二维码
            generateQRCode(req, resp);
        } else if ("/refresh-token".equals(pathInfo)) {
            // 动态刷新Token
            refreshToken(req, resp);
        } else if (pathInfo.startsWith("/start/")) {
            startSignIn(req, resp, pathInfo);
        } else if (pathInfo.startsWith("/end/")) {
            endSignIn(req, resp, pathInfo);
        } else if (pathInfo.startsWith("/stats/")) {
            showStats(req, resp, pathInfo);
        } else {
            resp.sendError(404);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String pathInfo = req.getPathInfo();
        if ("/create".equals(pathInfo)) {
            createSignIn(req, resp);
        } else {
            resp.sendError(404);
        }
    }

    /**
     * 签到管理首页 - 展示所有签到会话
     */
    private void showAdminPage(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String clazzIdStr = req.getParameter("clazzId");
        List<SignInSession> sessions;
        if (clazzIdStr != null && !clazzIdStr.isEmpty()) {
            Integer clazzId = Integer.parseInt(clazzIdStr);
            sessions = service.listSessionsByClazz(clazzId);
        } else {
            // 查询所有班级的签到会话
            sessions = service.listAllClazzes().stream()
                    .flatMap(c -> service.listSessionsByClazz(c.getId()).stream())
                    .collect(java.util.stream.Collectors.toList());
        }

        // 为每个会话计算已签到人数和总人数
        for (SignInSession session : sessions) {
            int signedCount = service.countSignedIn(session.getId());
            int totalCount = service.countStudentsByClazz(session.getClazzId());
            session.setSignedCount(signedCount);
            session.setTotalCount(totalCount);
        }

        req.setAttribute("sessions", sessions);
        req.setAttribute("clazzes", service.listAllClazzes());
        req.getRequestDispatcher("/pages/signin-admin.jsp").forward(req, resp);
    }

    /**
     * 创建签到会话
     */
    private void createSignIn(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");

        String title = req.getParameter("title");
        String clazzIdStr = req.getParameter("clazzId");

        if (title == null || title.isEmpty() || clazzIdStr == null) {
            writeJson(resp, Result.error("参数不完整"));
            return;
        }

        try {
            Integer clazzId = Integer.parseInt(clazzIdStr);
            SignInSession session = service.createSession(title, clazzId);
            if (session != null) {
                writeJson(resp, Result.success("签到创建成功", session));
            } else {
                writeJson(resp, Result.error("创建失败"));
            }
        } catch (NumberFormatException e) {
            writeJson(resp, Result.error("参数错误"));
        }
    }

    /**
     * 生成二维码
     *
     * 【核心流程】
     * 1. 根据签到会话ID找到对应的Token
     * 2. 用Token构建签到URL
     * 3. 将URL编码为二维码图片
     * 4. 将图片Base64编码后返回给前端
     */
    private void generateQRCode(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {
        resp.setContentType("application/json;charset=UTF-8");

        String sessionIdStr = req.getParameter("sessionId");
        if (sessionIdStr == null) {
            writeJson(resp, Result.error("缺少参数"));
            return;
        }

        try {
            Integer sessionId = Integer.parseInt(sessionIdStr);
            SignInSession session = service.getSessionById(sessionId);
            if (session == null) {
                writeJson(resp, Result.error("签到会话不存在"));
                return;
            }

            // 构建签到URL：http://host:port/QRSignIn/sign?token=xxxx
            String signInUrl = WebUtil.buildSignInUrl(req, session.getToken());

            // 生成二维码的Base64编码
            String qrCodeBase64 = QRCodeUtil.generateQRCodeBase64(signInUrl, 300, 300);

            // 返回二维码数据
            Map<String, String> data = new HashMap<>();
            data.put("qrCode", "data:image/png;base64," + qrCodeBase64);
            data.put("signInUrl", signInUrl);
            data.put("token", session.getToken());

            writeJson(resp, Result.success(data));
        } catch (Exception e) {
            e.printStackTrace();
            writeJson(resp, Result.error("二维码生成失败"));
        }
    }

    /**
     * 动态刷新Token - 核心接口
     *
     * 生成新的token替换旧的，让旧二维码立即失效。
     * 前端每30秒调用一次此接口，实现二维码自动刷新。
     */
    private void refreshToken(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {
        resp.setContentType("application/json;charset=UTF-8");

        String sessionIdStr = req.getParameter("sessionId");
        if (sessionIdStr == null) {
            writeJson(resp, Result.error("缺少参数"));
            return;
        }

        try {
            Integer sessionId = Integer.parseInt(sessionIdStr);
            SignInSession session = service.refreshToken(sessionId);
            if (session == null) {
                writeJson(resp, Result.error("刷新失败，签到可能已结束"));
                return;
            }

            // 用新token构建签到URL和二维码
            String signInUrl = WebUtil.buildSignInUrl(req, session.getToken());
            String qrCodeBase64 = QRCodeUtil.generateQRCodeBase64(signInUrl, 300, 300);

            Map<String, String> data = new HashMap<>();
            data.put("qrCode", "data:image/png;base64," + qrCodeBase64);
            data.put("signInUrl", signInUrl);
            data.put("token", session.getToken());

            writeJson(resp, Result.success(data));
        } catch (Exception e) {
            e.printStackTrace();
            writeJson(resp, Result.error("Token刷新失败"));
        }
    }

    /**
     * 开始签到
     */
    private void startSignIn(HttpServletRequest req, HttpServletResponse resp, String pathInfo)
            throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        try {
            Integer id = Integer.parseInt(pathInfo.substring("/start/".length()));
            boolean success = service.startSession(id);
            writeJson(resp, success ? Result.success("签到已开始", null) : Result.error("操作失败"));
        } catch (NumberFormatException e) {
            writeJson(resp, Result.error("参数错误"));
        }
    }

    /**
     * 结束签到
     */
    private void endSignIn(HttpServletRequest req, HttpServletResponse resp, String pathInfo)
            throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        try {
            Integer id = Integer.parseInt(pathInfo.substring("/end/".length()));
            boolean success = service.endSession(id);
            writeJson(resp, success ? Result.success("签到已结束", null) : Result.error("操作失败"));
        } catch (NumberFormatException e) {
            writeJson(resp, Result.error("参数错误"));
        }
    }

    /**
     * 签到统计
     */
    private void showStats(HttpServletRequest req, HttpServletResponse resp, String pathInfo)
            throws ServletException, IOException {
        try {
            Integer sessionId = Integer.parseInt(pathInfo.substring("/stats/".length()));
            SignInSession session = service.getSessionById(sessionId);
            if (session == null) {
                resp.sendError(404);
                return;
            }

            // 获取签到记录和缺勤学生
            List<com.qrsignin.model.SignInRecord> records = service.getSignInRecords(sessionId);
            List<com.qrsignin.model.SignInRecord> absents = service.getAbsentStudents(sessionId, session.getClazzId());
            int totalCount = service.countStudentsByClazz(session.getClazzId());

            req.setAttribute("session", session);
            req.setAttribute("records", records);
            req.setAttribute("absents", absents);
            req.setAttribute("totalCount", totalCount);
            req.setAttribute("signedCount", records.size());

            req.getRequestDispatcher("/pages/signin-stats.jsp").forward(req, resp);
        } catch (NumberFormatException e) {
            resp.sendError(400);
        }
    }

    private void writeJson(HttpServletResponse resp, Object obj) throws IOException {
        PrintWriter out = resp.getWriter();
        out.print(gson.toJson(obj));
        out.flush();
    }
}
