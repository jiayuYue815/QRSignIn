package com.qrsignin.util;

import javax.servlet.http.HttpServletRequest;

/**
 * HTTP工具类
 */
public class WebUtil {

    /**
     * 获取客户端真实IP地址
     *
     * 在实际部署中，请求通常经过反向代理（如Nginx），
     * 此时 getRemoteAddr() 返回的是代理服务器的IP，不是客户端IP。
     * 真实的客户端IP被代理服务器放在 X-Forwarded-For 请求头中。
     */
    public static String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // X-Forwarded-For 可能包含多个IP（经过多级代理），取第一个
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }

    /**
     * 构建签到URL
     * 支持Nginx反向代理：优先使用 X-Forwarded-* 头信息获取真实的协议、端口
     * @param request HttpServletRequest
     * @param token 签到令牌
     * @return 完整的签到URL
     */
    public static String buildSignInUrl(HttpServletRequest request, String token) {
        // 优先从代理头获取真实协议和端口（Nginx反向代理时使用）
        String scheme = request.getHeader("X-Forwarded-Proto");
        if (scheme == null || scheme.isEmpty()) {
            scheme = request.getScheme();
        }

        String serverName = request.getServerName();
        String contextPath = request.getContextPath();

        // 获取真实端口（Nginx通过 X-Forwarded-Port 传递）
        int serverPort = request.getServerPort();
        String forwardedPort = request.getHeader("X-Forwarded-Port");
        if (forwardedPort != null && !forwardedPort.isEmpty()) {
            try {
                serverPort = Integer.parseInt(forwardedPort);
            } catch (NumberFormatException e) {
                // 忽略，使用原始端口
            }
        }

        // 如果是localhost访问，替换为局域网IP，方便手机扫码
        if ("localhost".equals(serverName) || "127.0.0.1".equals(serverName)
                || "0:0:0:0:0:0:0:1".equals(serverName)) {
            try {
                serverName = java.net.InetAddress.getLocalHost().getHostAddress();
            } catch (Exception e) {
                serverName = "192.168.233.218";
            }
        }

        StringBuilder url = new StringBuilder();
        url.append(scheme).append("://").append(serverName);

        // 非标准端口需要加端口号
        if (("http".equals(scheme) && serverPort != 80)
                || ("https".equals(scheme) && serverPort != 443)) {
            url.append(":").append(serverPort);
        }

        url.append(contextPath).append("/sign?token=").append(token);
        return url.toString();
    }
}
