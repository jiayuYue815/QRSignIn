<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>学生签到 - QRSignIn</title>
    <link href="https://cdn.bootcdn.net/ajax/libs/twitter-bootstrap/4.6.2/css/bootstrap.min.css" rel="stylesheet">
    <style>
        body {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            min-height: 100vh;
            display: flex;
            align-items: center;
            justify-content: center;
        }
        .sign-card {
            border-radius: 20px;
            box-shadow: 0 20px 60px rgba(0,0,0,0.3);
            border: none;
            max-width: 420px;
            width: 100%;
        }
        .sign-header {
            background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%);
            border-radius: 20px 20px 0 0 !important;
            color: white;
            text-align: center;
            padding: 30px;
        }
        .sign-header h2 { font-weight: 700; }
        .btn-sign {
            background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%);
            border: none;
            padding: 12px;
            font-size: 1.1rem;
            font-weight: 600;
        }
        .btn-sign:hover {
            opacity: 0.9;
            background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%);
        }
    </style>
</head>
<body>
<div class="card sign-card">
    <div class="card-header sign-header">
        <h2>✅ 课堂签到</h2>
        <p class="mb-0">${session.title}</p>
        <small>${session.clazzName}</small>
    </div>
    <div class="card-body p-4">
        <div id="signForm">
            <div class="form-group">
                <label for="studentNo">请输入学号</label>
                <input type="text" class="form-control form-control-lg" id="studentNo"
                       placeholder="例如：2023010101" required autofocus>
                <small class="text-muted">请输入您的学号完成签到</small>
            </div>
            <button class="btn btn-primary btn-block btn-sign" onclick="doSignIn()">
                确认签到
            </button>
        </div>
        <div id="signResult" style="display: none;" class="text-center py-3">
        </div>
    </div>
</div>

<script src="https://cdn.bootcdn.net/ajax/libs/jquery/3.6.4/jquery.min.js"></script>
<script>
    function doSignIn() {
        var studentNo = document.getElementById('studentNo').value.trim();
        if (!studentNo) {
            alert('请输入学号！');
            return;
        }

        $.post('${pageContext.request.contextPath}/sign', {
            token: '${token}',
            studentNo: studentNo
        }, function(res) {
            var resultDiv = document.getElementById('signResult');
            var formDiv = document.getElementById('signForm');
            formDiv.style.display = 'none';
            resultDiv.style.display = 'block';

            if (res.code === 200) {
                resultDiv.innerHTML = '<div style="font-size:4rem;">🎉</div>' +
                    '<h3 class="text-success mt-2">签到成功！</h3>' +
                    '<p class="text-muted">' + res.message + '</p>';
            } else {
                resultDiv.innerHTML = '<div style="font-size:4rem;">😢</div>' +
                    '<h3 class="text-danger mt-2">签到失败</h3>' +
                    '<p class="text-muted">' + res.message + '</p>' +
                    '<button class="btn btn-outline-primary btn-sm mt-2" onclick="retry()">重试</button>';
            }
        });
    }

    // 回车键签到
    document.getElementById('studentNo').addEventListener('keyup', function(e) {
        if (e.key === 'Enter') doSignIn();
    });

    function retry() {
        document.getElementById('signForm').style.display = 'block';
        document.getElementById('signResult').style.display = 'none';
        document.getElementById('studentNo').value = '';
        document.getElementById('studentNo').focus();
    }
</script>
</body>
</html>
