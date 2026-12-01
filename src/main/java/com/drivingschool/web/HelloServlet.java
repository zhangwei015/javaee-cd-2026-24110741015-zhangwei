package com.drivingschool.web;

import javax.servlet.ServletConfig;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * 实验一用的 Servlet 基础示例：映射 /hello。
 * 演示 Servlet 生命周期（init → service → destroy）与请求参数、响应编码。
 * 该 Servlet 不需要登录即可访问，仅用于课程实验验证。
 */
@WebServlet(name = "helloServlet", urlPatterns = "/hello", loadOnStartup = 1)
public class HelloServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        log("[Lifecycle] init() 执行，容器创建 Servlet 实例，只调用一次");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        // 先设置响应类型与字符集，再取 Writer，避免中文乱码
        resp.setContentType("text/html;charset=UTF-8");
        resp.setCharacterEncoding("UTF-8");
        String name = req.getParameter("name");
        String who = (name == null || name.trim().isEmpty()) ? "同学" : name.trim();
        String now = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
        log("[Lifecycle] service() 执行，处理一次请求，当前线程：" + Thread.currentThread().getName());
        System.out.println("[HelloServlet] 收到请求 " + req.getRequestURI() + "?name=" + name);

        PrintWriter out = resp.getWriter();
        out.write("<!DOCTYPE html><html lang=\"zh-CN\"><head><meta charset=\"UTF-8\">"
                + "<title>/hello</title></head><body style=\"font-family:Microsoft YaHei;padding:24px\">");
        out.write("<h2>Hello，" + who + "</h2>");
        out.write("<p>当前服务器时间：" + now + "</p>");
        out.write("<p>来自 Servlet 的自定义信息：这是 JavaEE8（javax.servlet）Servlet 响应，运行于 "
                + getServletContext().getServerInfo() + "</p>");
        out.write("<p>请求参数 name=" + (name == null ? "(未提供)" : name) + "</p>");
        out.write("</body></html>");
    }

    @Override
    public void destroy() {
        log("[Lifecycle] destroy() 执行，容器关闭或应用卸载，实例被回收");
    }
}
