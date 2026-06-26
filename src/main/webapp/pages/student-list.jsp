<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>学生管理 - QRSignIn</title>
    <link href="https://cdn.bootcdn.net/ajax/libs/twitter-bootstrap/4.6.2/css/bootstrap.min.css" rel="stylesheet">
    <style>
        body { background: #f5f7fa; }
        .page-header { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: white; padding: 20px 0; margin-bottom: 30px; }
    </style>
</head>
<body>
<div class="page-header">
    <div class="container d-flex justify-content-between align-items-center">
        <h2>👨‍🎓 学生管理</h2>
        <div>
            <a href="${pageContext.request.contextPath}/" class="btn btn-outline-light btn-sm mr-2">← 返回首页</a>
            <a href="${pageContext.request.contextPath}/login?action=logout" class="btn btn-outline-warning btn-sm">退出登录</a>
        </div>
    </div>
</div>
<div class="container">
    <!-- 班级筛选 -->
    <div class="card mb-4">
        <div class="card-body">
            <form method="get" class="form-inline">
                <label class="mr-2">选择班级：</label>
                <select name="clazzId" class="form-control mr-3" onchange="this.form.submit()">
                    <option value="">-- 全部 --</option>
                    <c:forEach items="${clazzes}" var="clazz">
                        <option value="${clazz.id}" ${currentClazzId == clazz.id ? 'selected' : ''}>${clazz.name}</option>
                    </c:forEach>
                </select>
            </form>
        </div>
    </div>

    <!-- 新增学生 -->
    <div class="card mb-4">
        <div class="card-header bg-primary text-white">
            <h5 class="mb-0">新增学生</h5>
        </div>
        <div class="card-body">
            <form id="addForm" class="form-inline">
                <div class="form-group mr-3">
                    <input type="text" class="form-control" id="studentNo" placeholder="学号" required>
                </div>
                <div class="form-group mr-3">
                    <input type="text" class="form-control" id="name" placeholder="姓名" required>
                </div>
                <div class="form-group mr-3">
                    <select class="form-control" id="clazzId" required>
                        <option value="">选择班级</option>
                        <c:forEach items="${clazzes}" var="clazz">
                            <option value="${clazz.id}">${clazz.name}</option>
                        </c:forEach>
                    </select>
                </div>
                <button type="submit" class="btn btn-primary">添加</button>
            </form>
        </div>
    </div>

    <!-- 学生列表 -->
    <div class="card">
        <div class="card-header">
            <h5 class="mb-0">学生列表</h5>
        </div>
        <div class="card-body">
            <table class="table table-hover">
                <thead class="thead-light">
                    <tr>
                        <th>ID</th>
                        <th>学号</th>
                        <th>姓名</th>
                        <th>班级</th>
                        <th>创建时间</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach items="${students}" var="s">
                        <tr>
                            <td>${s.id}</td>
                            <td>${s.studentNo}</td>
                            <td>${s.name}</td>
                            <td>${s.clazzName}</td>
                            <td>${s.createTime}</td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty students}">
                        <tr><td colspan="5" class="text-center text-muted">请选择班级并添加学生</td></tr>
                    </c:if>
                </tbody>
            </table>
        </div>
    </div>
</div>

<script src="https://cdn.bootcdn.net/ajax/libs/jquery/3.6.4/jquery.min.js"></script>
<script>
    document.getElementById('addForm').addEventListener('submit', function(e) {
        e.preventDefault();
        $.post('${pageContext.request.contextPath}/student/add', {
            studentNo: document.getElementById('studentNo').value,
            name: document.getElementById('name').value,
            clazzId: document.getElementById('clazzId').value
        }, function(res) {
            if (res.code === 200) {
                alert('添加成功！');
                location.reload();
            } else {
                alert(res.message);
            }
        });
    });
</script>
</body>
</html>
