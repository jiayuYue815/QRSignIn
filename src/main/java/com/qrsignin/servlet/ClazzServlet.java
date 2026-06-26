package com.qrsignin.servlet;

import com.google.gson.Gson;
import com.qrsignin.model.Clazz;
import com.qrsignin.model.Result;
import com.qrsignin.service.SignInService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

/**
 * 班级管理Servlet
 *
 * 【MVC中的Controller（控制器）】
 * Servlet在MVC架构中扮演控制器的角色：
 *   - Model：实体类 + DAO + Service（数据处理）
 *   - View：JSP页面（数据展示）
 *   - Controller：Servlet（接收请求，调用Service，转发到View）
 *
 * Servlet的职责：
 *   1. 接收HTTP请求
 *   2. 提取请求参数
 *   3. 调用Service层处理业务
 *   4. 将结果放入request域或以JSON返回
 *   5. 转发/重定向到JSP页面
 *
 * 注意：Servlet中不应该有业务逻辑，所有业务逻辑都在Service中。
 */
@WebServlet("/clazz/*")
public class ClazzServlet extends HttpServlet {

    private final SignInService service = new SignInService();
    private final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String pathInfo = req.getPathInfo();
        if (pathInfo == null || "/".equals(pathInfo) || "/list".equals(pathInfo)) {
            // 班级列表页面
            listClazzes(req, resp);
        } else if (pathInfo.startsWith("/delete/")) {
            // 删除班级
            deleteClazz(req, resp, pathInfo);
        } else {
            resp.sendError(404);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String pathInfo = req.getPathInfo();
        if ("/add".equals(pathInfo)) {
            addClazz(req, resp);
        } else {
            resp.sendError(404);
        }
    }

    /**
     * 班级列表页面
     */
    private void listClazzes(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        List<Clazz> clazzes = service.listAllClazzes();
        req.setAttribute("clazzes", clazzes);
        req.getRequestDispatcher("/pages/clazz-list.jsp").forward(req, resp);
    }

    /**
     * 新增班级
     */
    private void addClazz(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");

        String name = req.getParameter("name");
        String description = req.getParameter("description");

        Clazz clazz = new Clazz(name, description);
        boolean success = service.addClazz(clazz);

        Result<Boolean> result = success
                ? Result.success("班级创建成功", true)
                : Result.error("班级名称已存在");

        writeJson(resp, result);
    }

    /**
     * 删除班级
     */
    private void deleteClazz(HttpServletRequest req, HttpServletResponse resp, String pathInfo)
            throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        try {
            Integer id = Integer.parseInt(pathInfo.substring("/delete/".length()));
            boolean success = service.deleteClazz(id);
            Result<Boolean> result = success
                    ? Result.success("删除成功", true)
                    : Result.error("删除失败");
            writeJson(resp, result);
        } catch (NumberFormatException e) {
            writeJson(resp, Result.error("参数错误"));
        }
    }

    /**
     * 向响应中写入JSON
     * 使用Google的Gson库将Java对象序列化为JSON字符串。
     *
     * 【JSON序列化原理】
     * Gson通过Java反射机制，读取对象的字段名和值，
     * 自动转换为JSON格式：{"name":"xxx","id":1}
     */
    private void writeJson(HttpServletResponse resp, Object obj) throws IOException {
        PrintWriter out = resp.getWriter();
        out.print(gson.toJson(obj));
        out.flush();
    }
}
