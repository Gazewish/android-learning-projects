package com.lab.jsonserver;

import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * 连通性与 JSON 数组解析测试 Servlet
 * URL: /UserJsonServer/test
 */
public class TestServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        handleTest(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        handleTest(req, resp);
    }

    private void handleTest(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");

        String now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        String usersJson = UserStore.buildUsersJsonArray();
        int count = UserStore.getAllUsers().size();

        String json = "{"
                + "\"code\":200,"
                + "\"status\":\"success\","
                + "\"server\":\"Apache Tomcat 10.1\","
                + "\"msg\":\"Tomcat JSON 接口连通正常\","
                + "\"serverTime\":\"" + now + "\","
                + "\"userCount\":" + count + ","
                + "\"users\":" + usersJson
                + "}";

        System.out.println("[Tomcat-TestServlet] 测试接口被访问, 当前用户数=" + count);
        PrintWriter out = resp.getWriter();
        out.print(json);
    }
}
