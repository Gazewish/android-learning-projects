package com.lab.jsonserver;

import java.io.IOException;
import java.io.PrintWriter;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * 用户登录 Servlet：接收用户名与密码，返回 JSON 格式验证结果
 * URL: /UserJsonServer/login
 */
public class LoginServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        handleLogin(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        handleLogin(req, resp);
    }

    private void handleLogin(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");

        String[] creds = UserStore.extractCredentials(req);
        String username = creds[0];
        String password = YOUR_SECRET_HERE;

        PrintWriter out = resp.getWriter();
        if (username.isEmpty() || password.isEmpty()) {
            out.print("{\"code\":400,\"status\":\"fail\",\"msg\":\"用户名和密码不能为空\"}");
            return;
        }

        UserStore.User user = UserStore.authenticate(username, password);
        if (user != null) {
            String json = "{\"code\":200,\"status\":\"success\",\"msg\":\"登录成功，欢迎回来 "
                    + UserStore.escapeJson(user.username) + "！\","
                    + "\"user\":{\"id\":" + user.id
                    + ",\"username\":\"" + UserStore.escapeJson(user.username) + "\"}}";
            System.out.println("[Tomcat-LoginServlet] 登录成功: username=" + user.username + " -> " + json);
            out.print(json);
        } else {
            String json = "{\"code\":401,\"status\":\"fail\",\"msg\":\"登录失败：用户名或密码错误\"}";
            System.out.println("[Tomcat-LoginServlet] 登录失败: username=" + username);
            out.print(json);
        }
    }
}
