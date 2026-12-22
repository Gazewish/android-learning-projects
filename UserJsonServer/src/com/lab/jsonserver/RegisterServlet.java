package com.lab.jsonserver;

import java.io.IOException;
import java.io.PrintWriter;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * 用户注册 Servlet：新增用户并返回 JSON 结果
 * URL: /UserJsonServer/register
 */
public class RegisterServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        handleRegister(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        handleRegister(req, resp);
    }

    private void handleRegister(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");

        String[] creds = UserStore.extractCredentials(req);
        String username = creds[0];
        String password = YOUR_SECRET_HERE;

        PrintWriter out = resp.getWriter();
        if (username.isEmpty() || password.isEmpty()) {
            out.print("{\"code\":400,\"status\":\"fail\",\"msg\":\"注册失败：用户名和密码不能为空\"}");
            return;
        }

        UserStore.User created = UserStore.register(username, password);
        if (created != null) {
            String json = "{\"code\":200,\"status\":\"success\",\"msg\":\"注册成功！请使用新账号登录\","
                    + "\"user\":{\"id\":" + created.id
                    + ",\"username\":\"" + UserStore.escapeJson(created.username) + "\"}}";
            System.out.println("[Tomcat-RegisterServlet] 注册成功: username=" + created.username);
            out.print(json);
        } else {
            String json = "{\"code\":409,\"status\":\"fail\",\"msg\":\"注册失败：用户名 ["
                    + UserStore.escapeJson(username) + "] 已存在\"}";
            System.out.println("[Tomcat-RegisterServlet] 用户名重复: " + username);
            out.print(json);
        }
    }
}
