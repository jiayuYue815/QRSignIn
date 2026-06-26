<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>签到管理 - QRSignIn</title>
    <link href="https://cdn.bootcdn.net/ajax/libs/twitter-bootstrap/4.6.2/css/bootstrap.min.css" rel="stylesheet">
    <style>
        body { background: #f5f7fa; }
        .page-header { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: white; padding: 20px 0; margin-bottom: 30px; }
        .status-badge { font-size: 0.85rem; }
        .status-0 { background-color: #6c757d; }
        .status-1 { background-color: #28a745; animation: blink 1.5s infinite; }
        .status-2 { background-color: #dc3545; }
        @keyframes blink { 0%,100%{opacity:1} 50%{opacity:0.6} }
        .qr-modal-img { max-width: 300px; display: block; margin: 0 auto; }
        .progress-bar-custom { transition: width 0.5s ease; }
    </style>
</head>
<body>
<div class="page-header">
    <div class="container d-flex justify-content-between align-items-center">
        <h2>📋 签到管理</h2>
        <div>
            <a href="${pageContext.request.contextPath}/" class="btn btn-outline-light btn-sm mr-2">← 返回首页</a>
            <a href="${pageContext.request.contextPath}/login?action=logout" class="btn btn-outline-warning btn-sm">退出登录</a>
        </div>
    </div>
</div>
<div class="container">
    <!-- 创建签到 -->
    <div class="card mb-4">
        <div class="card-header bg-primary text-white">
            <h5 class="mb-0">创建签到会话</h5>
        </div>
        <div class="card-body">
            <form id="createForm" class="form-inline">
                <div class="form-group mr-3">
                    <input type="text" class="form-control" id="title" placeholder="签到标题（如：第3次课签到）" required>
                </div>
                <div class="form-group mr-3">
                    <select class="form-control" id="clazzId" required>
                        <option value="">选择班级</option>
                        <c:forEach items="${clazzes}" var="clazz">
                            <option value="${clazz.id}">${clazz.name}</option>
                        </c:forEach>
                    </select>
                </div>
                <button type="submit" class="btn btn-success">创建签到</button>
            </form>
        </div>
    </div>

    <!-- 签到会话列表 -->
    <div class="card">
        <div class="card-header d-flex justify-content-between align-items-center">
            <h5 class="mb-0">签到会话</h5>
            <select id="filterClazz" class="form-control form-control-sm" style="width:auto;"
                    onchange="location.href='${pageContext.request.contextPath}/admin/signin/list?clazzId='+this.value">
                <option value="">全部班级</option>
                <c:forEach items="${clazzes}" var="clazz">
                    <option value="${clazz.id}">${clazz.name}</option>
                </c:forEach>
            </select>
        </div>
        <div class="card-body">
            <c:forEach items="${sessions}" var="session">
                <div class="card mb-3 border-left-primary">
                    <div class="card-body">
                        <div class="d-flex justify-content-between align-items-center">
                            <div>
                                <h5 class="mb-1">
                                    ${session.title}
                                    <c:choose>
                                        <c:when test="${session.status == 0}">
                                            <span class="badge status-badge status-0">未开始</span>
                                        </c:when>
                                        <c:when test="${session.status == 1}">
                                            <span class="badge status-badge status-1">进行中</span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="badge status-badge status-2">已结束</span>
                                        </c:otherwise>
                                    </c:choose>
                                </h5>
                                <p class="mb-1 text-muted">班级：${session.clazzName} | 创建时间：${session.createTime}</p>
                            </div>
                            <div>
                                <!-- 签到进度 -->
                                <div class="mb-2" style="width: 150px;">
                                    <div class="progress" style="height: 20px;">
                                        <div class="progress-bar progress-bar-custom ${session.signInRate >= 80 ? 'bg-success' : session.signInRate >= 50 ? 'bg-warning' : 'bg-danger'}"
                                             style="width: ${session.signInRate}%">
                                            ${session.signedCount}/${session.totalCount}
                                        </div>
                                    </div>
                                </div>
                                <div class="btn-group btn-group-sm">
                                    <c:if test="${session.status == 0}">
                                        <button class="btn btn-success" onclick="startSignIn(${session.id})">开始</button>
                                    </c:if>
                                    <c:if test="${session.status == 1}">
                                        <button class="btn btn-info" onclick="showQRCode(${session.id})">二维码</button>
                                        <button class="btn btn-warning" onclick="endSignIn(${session.id})">结束</button>
                                    </c:if>
                                    <a href="${pageContext.request.contextPath}/admin/signin/stats/${session.id}"
                                       class="btn btn-primary">统计</a>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
            </c:forEach>
            <c:if test="${empty sessions}">
                <p class="text-center text-muted py-4">暂无签到会话，请先创建</p>
            </c:if>
        </div>
    </div>
</div>

<!-- 二维码弹窗 -->
<div class="modal fade" id="qrModal" tabindex="-1">
    <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content">
            <div class="modal-header">
                <h5 class="modal-title">📱 扫码签到（动态二维码）</h5>
                <button type="button" class="close" data-dismiss="modal">&times;</button>
            </div>
            <div class="modal-body text-center">
                <p class="text-muted">二维码每 <strong>30秒</strong> 自动刷新，旧二维码自动失效</p>
                <div style="position:relative; display:inline-block;">
                    <img id="qrImage" class="qr-modal-img" src="" alt="二维码加载中...">
                </div>
                <div class="mt-3">
                    <div class="d-flex align-items-center justify-content-center mb-2">
                        <span class="text-muted mr-2">下次刷新：</span>
                        <span id="countdown" class="badge badge-primary" style="font-size:1rem;">30</span>
                        <span class="text-muted ml-1">秒</span>
                        <button class="btn btn-sm btn-outline-primary ml-3" onclick="manualRefresh()">
                            🔄 立即刷新
                        </button>
                    </div>
                    <div class="progress" style="height: 4px;">
                        <div id="countdownBar" class="progress-bar bg-primary progress-bar-striped progress-bar-animated"
                             style="width: 100%"></div>
                    </div>
                </div>
                <div class="mt-3">
                    <small class="text-muted">签到链接：</small>
                    <div class="input-group mt-1">
                        <input type="text" id="signInUrl" class="form-control" readonly>
                        <div class="input-group-append">
                            <button class="btn btn-outline-secondary" onclick="copyUrl()">复制</button>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </div>
</div>

<script src="https://cdn.bootcdn.net/ajax/libs/jquery/3.6.4/jquery.min.js"></script>
<script src="https://cdn.bootcdn.net/ajax/libs/twitter-bootstrap/4.6.2/js/bootstrap.bundle.min.js"></script>
<script>
    var basePath = '${pageContext.request.contextPath}';
    var currentSessionId = null;  // 当前显示二维码的会话ID
    var countdownTimer = null;    // 倒计时定时器
    var refreshInterval = 30;     // 刷新间隔（秒）
    var remainingSeconds = 30;    // 剩余秒数

    // 创建签到
    document.getElementById('createForm').addEventListener('submit', function(e) {
        e.preventDefault();
        $.post(basePath + '/admin/signin/create', {
            title: document.getElementById('title').value,
            clazzId: document.getElementById('clazzId').value
        }, function(res) {
            if (res.code === 200) {
                alert('签到创建成功！请点击"开始"按钮开启签到');
                location.reload();
            } else {
                alert(res.message);
            }
        });
    });

    // 开始签到
    function startSignIn(id) {
        if (!confirm('确定开始签到？')) return;
        $.get(basePath + '/admin/signin/start/' + id, function(res) {
            if (res.code === 200) {
                alert('签到已开始！');
                location.reload();
            } else {
                alert(res.message);
            }
        });
    }

    // 结束签到
    function endSignIn(id) {
        if (!confirm('确定结束签到？结束后学生将无法再签到')) return;
        $.get(basePath + '/admin/signin/end/' + id, function(res) {
            if (res.code === 200) {
                alert('签到已结束！');
                location.reload();
            } else {
                alert(res.message);
            }
        });
    }

    // 显示二维码（首次打开弹窗）
    function showQRCode(sessionId) {
        currentSessionId = sessionId;
        $.get(basePath + '/admin/signin/qrcode', {sessionId: sessionId}, function(res) {
            if (res.code === 200) {
                $('#qrImage').attr('src', res.data.qrCode);
                $('#signInUrl').val(res.data.signInUrl);
                $('#qrModal').modal('show');
                startCountdown();
            } else {
                alert(res.message);
            }
        });
    }

    // 手动刷新二维码
    function manualRefresh() {
        refreshQRCode();
    }

    // 自动刷新二维码（调用refresh-token接口，生成新token）
    function refreshQRCode() {
        if (!currentSessionId) return;
        $.get(basePath + '/admin/signin/refresh-token', {sessionId: currentSessionId}, function(res) {
            if (res.code === 200) {
                // 添加过渡动画
                var img = $('#qrImage');
                img.css('opacity', '0.3');
                setTimeout(function() {
                    img.attr('src', res.data.qrCode);
                    $('#signInUrl').val(res.data.signInUrl);
                    img.css('opacity', '1');
                }, 200);
                // 重置倒计时
                remainingSeconds = refreshInterval;
                updateCountdownUI();
            } else {
                // 刷新失败（签到可能已结束），停止倒计时
                stopCountdown();
                alert(res.message);
            }
        });
    }

    // 启动倒计时
    function startCountdown() {
        stopCountdown();  // 先清除旧的
        remainingSeconds = refreshInterval;
        updateCountdownUI();

        countdownTimer = setInterval(function() {
            remainingSeconds--;
            updateCountdownUI();

            if (remainingSeconds <= 0) {
                refreshQRCode();  // 自动刷新
            }
        }, 1000);
    }

    // 停止倒计时
    function stopCountdown() {
        if (countdownTimer) {
            clearInterval(countdownTimer);
            countdownTimer = null;
        }
    }

    // 更新倒计时UI
    function updateCountdownUI() {
        $('#countdown').text(remainingSeconds);
        var percent = (remainingSeconds / refreshInterval) * 100;
        $('#countdownBar').css('width', percent + '%');

        // 颜色变化：>10秒蓝色，5-10秒黄色，<5秒红色
        var bar = $('#countdownBar');
        var badge = $('#countdown');
        bar.removeClass('bg-primary bg-warning bg-danger');
        badge.removeClass('badge-primary badge-warning badge-danger');
        if (remainingSeconds > 10) {
            bar.addClass('bg-primary');
            badge.addClass('badge-primary');
        } else if (remainingSeconds > 5) {
            bar.addClass('bg-warning');
            badge.addClass('badge-warning');
        } else {
            bar.addClass('bg-danger');
            badge.addClass('badge-danger');
        }
    }

    // 弹窗关闭时停止倒计时
    $('#qrModal').on('hidden.bs.modal', function() {
        stopCountdown();
        currentSessionId = null;
    });

    // 复制链接
    function copyUrl() {
        var input = document.getElementById('signInUrl');
        input.select();
        document.execCommand('copy');
        alert('链接已复制到剪贴板！');
    }
</script>
</body>
</html>
