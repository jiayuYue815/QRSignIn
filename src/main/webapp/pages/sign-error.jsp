<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>签到提示 - QRSignIn</title>
    <link href="https://cdn.bootcdn.net/ajax/libs/twitter-bootstrap/4.6.2/css/bootstrap.min.css" rel="stylesheet">
    <style>
        body {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            min-height: 100vh;
            display: flex;
            align-items: center;
            justify-content: center;
        }
        .error-card {
            border-radius: 20px;
            box-shadow: 0 20px 60px rgba(0,0,0,0.3);
            border: none;
            max-width: 420px;
            width: 100%;
            text-align: center;
            padding: 40px;
        }
    </style>
</head>
<body>
<div class="card error-card">
    <div style="font-size:4rem;">⚠️</div>
    <h3 class="mt-3 text-warning">签到提示</h3>
    <p class="text-muted mt-2">${error}</p>
    <a href="javascript:history.back()" class="btn btn-outline-primary mt-3">返回</a>
</div>
</body>
</html>
