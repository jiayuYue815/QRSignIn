<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ page import="com.qrsignin.model.SignInRecord" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>签到统计 - QRSignIn</title>
    <link href="https://cdn.bootcdn.net/ajax/libs/twitter-bootstrap/4.6.2/css/bootstrap.min.css" rel="stylesheet">
    <style>
        body { background: #f5f7fa; }
        .page-header { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: white; padding: 20px 0; margin-bottom: 30px; }
        .stat-card { border-radius: 12px; border: none; box-shadow: 0 4px 15px rgba(0,0,0,0.08); }
        .stat-number { font-size: 2.5rem; font-weight: 700; }
    </style>
</head>
<body>
<div class="page-header">
    <div class="container d-flex justify-content-between align-items-center">
        <h2>📊 签到统计</h2>
        <div>
            <a href="${pageContext.request.contextPath}/admin/signin/list" class="btn btn-outline-light btn-sm mr-2">← 返回签到管理</a>
            <a href="${pageContext.request.contextPath}/login?action=logout" class="btn btn-outline-warning btn-sm">退出登录</a>
        </div>
    </div>
</div>
<div class="container">
    <!-- 签到信息概览 -->
    <div class="row mb-4">
        <div class="col-md-3 mb-3">
            <div class="card stat-card text-center p-4">
                <div class="stat-number text-primary">${totalCount}</div>
                <div class="text-muted">班级总人数</div>
            </div>
        </div>
        <div class="col-md-3 mb-3">
            <div class="card stat-card text-center p-4">
                <div class="stat-number text-success">${signedCount}</div>
                <div class="text-muted">已签到</div>
            </div>
        </div>
        <div class="col-md-3 mb-3">
            <div class="card stat-card text-center p-4">
                <div class="stat-number text-danger">${totalCount - signedCount}</div>
                <div class="text-muted">未签到</div>
            </div>
        </div>
        <div class="col-md-3 mb-3">
            <div class="card stat-card text-center p-4">
                <div class="stat-number ${totalCount > 0 && signedCount * 100 / totalCount >= 80 ? 'text-success' : 'text-warning'}">
                    ${totalCount > 0 ? String.format("%.1f", signedCount * 100.0 / totalCount) : 0}%
                </div>
                <div class="text-muted">签到率</div>
            </div>
        </div>
    </div>

    <!-- 签到详情 -->
    <div class="row">
        <!-- 已签到列表 -->
        <div class="col-md-6 mb-4">
            <div class="card">
                <div class="card-header bg-success text-white">
                    <h5 class="mb-0">✅ 已签到 (${signedCount}人)</h5>
                </div>
                <div class="card-body">
                    <table class="table table-sm">
                        <thead><tr><th>学号</th><th>姓名</th><th>签到时间</th></tr></thead>
                        <tbody>
                            <c:forEach items="${records}" var="r">
                                <tr>
                                    <td>${r.studentNo}</td>
                                    <td>${r.studentName}</td>
                                    <td>${r.signTime}</td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
        <!-- 缺勤列表 -->
        <div class="col-md-6 mb-4">
            <div class="card">
                <div class="card-header bg-danger text-white">
                    <h5 class="mb-0">❌ 未签到 (${totalCount - signedCount}人)</h5>
                </div>
                <div class="card-body">
                    <table class="table table-sm">
                        <thead><tr><th>学号</th><th>姓名</th><th>状态</th></tr></thead>
                        <tbody>
                            <c:forEach items="${absents}" var="a">
                                <tr>
                                    <td>${a.studentNo}</td>
                                    <td>${a.studentName}</td>
                                    <td><span class="badge badge-danger">缺勤</span></td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
    </div>
</div>
</body>
</html>
