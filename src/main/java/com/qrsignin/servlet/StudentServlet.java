package com.qrsignin.servlet;

import com.qrsignin.model.Student;
import com.qrsignin.service.SignInService;
import com.google.gson.Gson;
import com.qrsignin.model.Result;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

/**
 * 学生管理Servlet
 */
@WebServlet("/student/*")
public class StudentServlet extends HttpServlet {

    private final SignInService service = new SignInService();
    private final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String pathInfo = req.getPathInfo();
        if (pathInfo == null || "/".equals(pathInfo) || "/list".equals(pathInfo)) {
            listStudents(req, resp);
        } else {
            resp.sendError(404);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {
        String pathInfo = req.getPathInfo();
        if ("/add".equals(pathInfo)) {
            addStudent(req, resp);
        } else {
            resp.sendError(404);
        }
    }

    private void listStudents(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String clazzIdStr = req.getParameter("clazzId");
        if (clazzIdStr != null && !clazzIdStr.isEmpty()) {
            Integer clazzId = Integer.parseInt(clazzIdStr);
            List<Student> students = service.listStudentsByClazz(clazzId);
            req.setAttribute("students", students);
            req.setAttribute("currentClazzId", clazzId);
        }
        req.setAttribute("clazzes", service.listAllClazzes());
        req.getRequestDispatcher("/pages/student-list.jsp").forward(req, resp);
    }

    private void addStudent(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");

        String studentNo = req.getParameter("studentNo");
        String name = req.getParameter("name");
        String clazzIdStr = req.getParameter("clazzId");

        if (studentNo == null || name == null || clazzIdStr == null) {
            writeJson(resp, Result.error("参数不完整"));
            return;
        }

        try {
            Integer clazzId = Integer.parseInt(clazzIdStr);
            Student student = new Student(studentNo, name, clazzId);
            boolean success = service.addStudent(student);
            writeJson(resp, success ? Result.success("添加成功", true) : Result.error("学号已存在"));
        } catch (NumberFormatException e) {
            writeJson(resp, Result.error("参数错误"));
        }
    }

    private void writeJson(HttpServletResponse resp, Object obj) throws IOException {
        PrintWriter out = resp.getWriter();
        out.print(gson.toJson(obj));
        out.flush();
    }
}
