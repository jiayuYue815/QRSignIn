package com.qrsignin.util;

import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import java.io.IOException;

/**
 * 全局编码过滤器
 *
 * 【过滤器原理】
 * 过滤器是Servlet规范中的一种组件，它拦截请求和响应，
 * 在到达Servlet之前或离开Servlet之后执行额外的处理。
 *
 * 本过滤器的作用：
 * 解决中文乱码问题。Tomcat默认使用ISO-8859-1编码解析请求参数，
 * 而中文需要UTF-8编码，因此需要在Servlet处理之前统一设置编码。
 *
 * 执行流程：
 *   浏览器 → [EncodingFilter设置UTF-8] → Servlet → 响应
 */
@WebFilter("/*")
public class EncodingFilter implements Filter {

    private String encoding = "UTF-8";

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        String encodingParam = filterConfig.getInitParameter("encoding");
        if (encodingParam != null && !encodingParam.isEmpty()) {
            this.encoding = encodingParam;
        }
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        // 设置请求编码
        request.setCharacterEncoding(encoding);
        // 设置响应编码
        response.setCharacterEncoding(encoding);
        // 设置响应内容类型
        response.setContentType("text/html;charset=" + encoding);
        // 放行：将请求传递给下一个过滤器或Servlet
        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
        // 清理资源
    }
}
