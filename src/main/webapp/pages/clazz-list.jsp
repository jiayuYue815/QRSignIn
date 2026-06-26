<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>班级管理 - QRSignIn</title>
    <link href="https://cdn.bootcdn.net/ajax/libs/twitter-bootstrap/4.6.2/css/bootstrap.min.css" rel="stylesheet">
    <style>
        body { background: #f5f7fa; }
        .page-header { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: white; padding: 20px 0; margin-bottom: 30px; }
    </style>
</head>
<body>
<div class="page-header">
    <div class="container d-flex justify-content-between align-items-center">
        <h2>🏫 班级管理</h2>
        <div>
            <a href="${pageContext.request.contextPath}/" class="btn btn-outline-light btn-sm mr-2">← 返回首页</a>
            <a href="${pageContext.request.contextPath}/login?action=logout" class="btn btn-outline-warning btn-sm">退出登录</a>
        </div>
    </div>
</div>
<div class="container">
    <!-- 新增班级表单 -->
    <div class="card mb-4">
        <div class="card-header bg-primary text-white">
            <h5 class="mb-0">新增班级</h5>
        </div>
        <div class="card-body">
            <form id="addForm" class="form-inline">
                <div class="form-group mr-3">
                    <input type="text" class="form-control" id="name" placeholder="班级名称" required>
                </div>
                <div class="form-group mr-3">
                    <input type="text" class="form-control" id="description" placeholder="班级描述（可选）">
                </div>
                <button type="submit" class="btn btn-primary">添加</button>
            </form>
        </div>
    </div>

    <!-- 班级列表 -->
    <div class="card">
        <div class="card-header">
            <h5 class="mb-0">班级列表</h5>
        </div>
        <div class="card-body">
            <table class="table table-hover">
                <thead class="thead-light">
                    <tr>
                        <th>ID</th>
                        <th>班级名称</th>
                        <th>描述</th>
                        <th>创建时间</th>
                        <th>操作</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach items="${clazzes}" var="clazz">
                        <tr>
                            <td>${clazz.id}</td>
                            <td>${clazz.name}</td>
                            <td>${clazz.description}</td>
                            <td>${clazz.createTime}</td>
                            <td>
                                <button class="btn btn-danger btn-sm"
                                        onclick="deleteClazz(${clazz.id})">删除</button>
                            </td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty clazzes}">
                        <tr><td colspan="5" class="text-center text-muted">暂无班级，请添加</td></tr>
                    </c:if>
                </tbody>
            </table>
        </div>
    </div>
</div>

<script src="https://cdn.bootcdn.net/ajax/libs/jquery/3.6.4/jquery.min.js"></script>
<script src="https://cdn.bootcdn.net/ajax/libs/twitter-bootstrap/4.6.2/js/bootstrap.bundle.min.js"></script>
<script>
    // 添加班级
    document.getElementById('addForm').addEventListener('submit', function(e) {
        e.preventDefault();
        var name = document.getElementById('name').value;
        var description = document.getElementById('description').value;

        $.post('${pageContext.request.contextPath}/clazz/add', {
            name: name,
            description: description
        }, function(res) {
            if (res.code === 200) {
                alert('添加成功！');
                location.reload();
            } else {
                alert(res.message);
            }
        });
    });

    // 删除班级
    function deleteClazz(id) {
        if (!confirm('确定删除该班级？删除后班级下的学生和签到记录也会被删除！')) return;
        $.get('${pageContext.request.contextPath}/clazz/delete/' + id, function(res) {
            if (res.code === 200) {
                alert('删除成功！');
                location.reload();
            } else {
                alert(res.message);
            }
        });
    }
</script>
</body>
</html>
