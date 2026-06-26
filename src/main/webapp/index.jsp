<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>QRSignIn - 二维码签到系统</title>
    <link href="https://cdn.bootcdn.net/ajax/libs/twitter-bootstrap/4.6.2/css/bootstrap.min.css" rel="stylesheet">
    <style>
        body {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            min-height: 100vh;
            padding: 20px 0;
        }
        .main-card {
            border-radius: 15px;
            box-shadow: 0 10px 40px rgba(0,0,0,0.2);
            border: none;
        }
        .card-header {
            border-radius: 15px 15px 0 0 !important;
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            color: white;
            text-align: center;
            padding: 25px;
        }
        .card-header h1 {
            margin: 0;
            font-weight: 700;
        }
        .feature-card {
            transition: transform 0.3s, box-shadow 0.3s;
            border: none;
            border-radius: 12px;
            cursor: pointer;
        }
        .feature-card:hover {
            transform: translateY(-5px);
            box-shadow: 0 8px 25px rgba(0,0,0,0.15);
        }
        .feature-icon {
            font-size: 3rem;
            margin-bottom: 10px;
        }
        .qr-pulse {
            animation: pulse 2s infinite;
        }
        @keyframes pulse {
            0% { transform: scale(1); }
            50% { transform: scale(1.05); }
            100% { transform: scale(1); }
        }
        .footer-text {
            color: rgba(255,255,255,0.7);
            text-align: center;
            margin-top: 20px;
        }
        .user-badge {
            background: rgba(255,255,255,0.2);
            border-radius: 20px;
            padding: 5px 15px;
            display: inline-block;
            margin-bottom: 15px;
        }
        .login-prompt {
            background: rgba(255,255,255,0.1);
            border-radius: 12px;
            padding: 20px;
            text-align: center;
            color: white;
        }
        .login-prompt a {
            color: #ffd700;
            font-weight: bold;
        }
        .locked-overlay {
            position: relative;
            opacity: 0.6;
            pointer-events: none;
        }
        .locked-overlay::after {
            content: '🔒';
            position: absolute;
            top: 10px;
            right: 10px;
            font-size: 1.5rem;
        }
    </style>
</head>
<body>
<div class="container">
    <div class="row justify-content-center">
        <div class="col-lg-10">
            <div class="card main-card">
                <div class="card-header">
                    <h1 class="qr-pulse">📱 QRSignIn</h1>
                    <p class="mb-0 mt-2" style="font-size: 1.1rem;">二维码智能签到系统</p>

                    <%-- 登录状态显示 --%>
                    <c:choose>
                        <c:when test="${not empty sessionScope.admin}">
                            <div class="user-badge mt-3">
                                👤 ${sessionScope.admin.username} &nbsp;|&nbsp;
                                <a href="login?action=logout" style="color: #ffd700; text-decoration: none;">退出登录</a>
                            </div>
                        </c:when>
                        <c:otherwise>
                            <div class="user-badge mt-3" style="opacity: 0.7;">
                                🔒 未登录
                            </div>
                        </c:otherwise>
                    </c:choose>
                </div>
                <div class="card-body p-5">
                    <c:choose>
                        <%-- 已登录：显示完整功能 --%>
                        <c:when test="${not empty sessionScope.admin}">
                            <div class="row">
                                <!-- 班级管理 -->
                                <div class="col-md-4 mb-4">
                                    <a href="clazz/list" class="text-decoration-none">
                                        <div class="card feature-card text-center p-4">
                                            <div class="feature-icon">🏫</div>
                                            <h5>班级管理</h5>
                                            <p class="text-muted">创建和管理班级信息</p>
                                        </div>
                                    </a>
                                </div>
                                <!-- 学生管理 -->
                                <div class="col-md-4 mb-4">
                                    <a href="student/list" class="text-decoration-none">
                                        <div class="card feature-card text-center p-4">
                                            <div class="feature-icon">👨‍🎓</div>
                                            <h5>学生管理</h5>
                                            <p class="text-muted">添加和管理学生信息</p>
                                        </div>
                                    </a>
                                </div>
                                <!-- 签到管理 -->
                                <div class="col-md-4 mb-4">
                                    <a href="admin/signin/list" class="text-decoration-none">
                                        <div class="card feature-card text-center p-4">
                                            <div class="feature-icon">📋</div>
                                            <h5>签到管理</h5>
                                            <p class="text-muted">发起签到、生成二维码</p>
                                        </div>
                                    </a>
                                </div>
                            </div>

                            <!-- 系统说明 -->
                            <div class="alert alert-info mt-3" style="border-radius: 10px;">
                                <h5 class="alert-heading">📌 使用说明</h5>
                                <ol class="mb-0">
                                    <li><strong>创建班级</strong>：首先在"班级管理"中创建班级</li>
                                    <li><strong>添加学生</strong>：在"学生管理"中为学生选择班级并添加</li>
                                    <li><strong>发起签到</strong>：在"签到管理"中选择班级，创建签到会话</li>
                                    <li><strong>开始签到</strong>：点击"开始"后，再点击"二维码"按钮生成二维码</li>
                                    <li><strong>学生扫码</strong>：学生用手机扫描二维码，输入学号完成签到</li>
                                    <li><strong>结束统计</strong>：签到结束后查看签到统计和缺勤名单</li>
                                </ol>
                            </div>
                        </c:when>

                        <%-- 未登录：显示提示登录 --%>
                        <c:otherwise>
                            <div class="login-prompt mb-4">
                                <h4>🔐 管理功能需要登录</h4>
                                <p class="mt-2">请先<a href="login.jsp">登录管理员账号</a>后使用班级管理、学生管理和签到管理功能</p>
                            </div>

                            <div class="row">
                                <!-- 班级管理（锁定） -->
                                <div class="col-md-4 mb-4">
                                    <div class="card feature-card text-center p-4 locked-overlay">
                                        <div class="feature-icon">🏫</div>
                                        <h5>班级管理</h5>
                                        <p class="text-muted">创建和管理班级信息</p>
                                    </div>
                                </div>
                                <!-- 学生管理（锁定） -->
                                <div class="col-md-4 mb-4">
                                    <div class="card feature-card text-center p-4 locked-overlay">
                                        <div class="feature-icon">👨‍🎓</div>
                                        <h5>学生管理</h5>
                                        <p class="text-muted">添加和管理学生信息</p>
                                    </div>
                                </div>
                                <!-- 签到管理（锁定） -->
                                <div class="col-md-4 mb-4">
                                    <div class="card feature-card text-center p-4 locked-overlay">
                                        <div class="feature-icon">📋</div>
                                        <h5>签到管理</h5>
                                        <p class="text-muted">发起签到、生成二维码</p>
                                    </div>
                                </div>
                            </div>

                            <div class="text-center mt-3">
                                <a href="login.jsp" class="btn btn-lg btn-warning" style="border-radius: 25px; padding: 12px 40px;">
                                    🔑 点击登录
                                </a>
                            </div>
                        </c:otherwise>
                    </c:choose>
                </div>
            </div>
            <p class="footer-text">QRSignIn © 2026 | Java面向对象课程设计</p>
        </div>
    </div>
</div>
</body>
</html>
