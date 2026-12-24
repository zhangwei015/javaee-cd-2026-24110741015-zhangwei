package com.drivingschool.servlet;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Date;

/**
 * 实验一：Servlet 基础示例，响应 /hello。
 * 演示 Servlet 生命周期（init / service / destroy）、请求参数读取、
 * 响应内容类型与字符编码设置。
 */
@WebServlet(name = "helloServlet", urlPatterns = "/hello")
public class HelloServlet extends HttpServlet {

    /**
     * 初始化：Servlet 容器创建实例后调用一次。
     */
    @Override
    public void init() throws ServletException {
        System.out.println("[HelloServlet] init 初始化完成");
    }

    /**
     * 服务方法：每次请求都会进入，记录日志后交由 doGet 处理。
     */
    @Override
    protected void service(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        System.out.println("[HelloServlet] service 处理请求，访问路径：" + request.getRequestURI());
        super.service(request, response);
    }

    /**
     * 处理 GET 请求：读取 name 参数，返回服务器当前时间与自定义信息。
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        // 设置响应内容类型与字符编码，避免中文乱码
        response.setContentType("text/html;charset=UTF-8");

        String name = request.getParameter("name");
        if (name == null || name.trim().isEmpty()) {
            name = "同学";
        }

        PrintWriter writer = response.getWriter();
        writer.println("<!DOCTYPE html>");
        writer.println("<html lang=\"zh-CN\"><head><meta charset=\"UTF-8\"><title>Hello Servlet</title></head>");
        writer.println("<body>");
        writer.println("<h2>你好，" + name + "！欢迎进入 JavaEE8 Servlet 世界</h2>");
        writer.println("<p>服务器当前时间：" + new Date() + "</p>");
        writer.println("<p>技术基线：JavaEE8 / javax.servlet / Tomcat9 / MySQL8</p>");
        writer.println("</body></html>");
    }

    /**
     * 销毁：容器卸载 Servlet 前调用一次。
     */
    @Override
    public void destroy() {
        System.out.println("[HelloServlet] destroy 销毁实例");
    }
}
