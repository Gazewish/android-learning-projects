package com.lab.jsonserver;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import jakarta.servlet.http.HttpServletRequest;

/**
 * 内存用户数据仓库与轻量级 JSON 工具类
 * 预置演示账号 tan / 123456（与实验界面一致）
 */
public class UserStore {

    public static class User {
        public final int id;
        public final String username;
        public final String password;

        public User(int id, String username, String password) {
            this.id = id;
            this.username = username;
            this.password = YOUR_SECRET_HERE;
        }
    }

    private static final AtomicInteger NEXT_ID = new AtomicInteger(1);
    private static final Map<String, User> USERS = new LinkedHashMap<>();

    static {
        addInitialUser("tan", "123456");
        addInitialUser("yan", "123456");
        addInitialUser("zhangsan", "123");
    }

    private static void addInitialUser(String username, String password) {
        int id = NEXT_ID.getAndIncrement();
        USERS.put(username, new User(id, username, password));
    }

    public static synchronized User authenticate(String username, String password) {
        if (username == null || password == null) {
            return null;
        }
        User u = USERS.get(username.trim());
        if (u != null && u.password.equals(password)) {
            return u;
        }
        return null;
    }

    public static synchronized User register(String username, String password) {
        String key = username.trim();
        if (USERS.containsKey(key)) {
            return null;
        }
        User u = new User(NEXT_ID.getAndIncrement(), key, password);
        USERS.put(key, u);
        return u;
    }

    public static synchronized List<User> getAllUsers() {
        return new ArrayList<>(USERS.values());
    }

    /**
     * 同时兼容 JSON 请求体与表单/URL 参数，便于 Android 客户端与浏览器直接测试
     */
    public static String[] extractCredentials(HttpServletRequest req) throws IOException {
        String username = req.getParameter("username");
        String password = YOUR_SECRET_HERE"password");

        if (username == null || password == null) {
            StringBuilder sb = new StringBuilder();
            try (BufferedReader reader = req.getReader()) {
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line);
                }
            }
            String body = sb.toString().trim();
            if (!body.isEmpty() && body.startsWith("{")) {
                if (username == null) {
                    username = extractJsonString(body, "username");
                }
                if (password == null) {
                    password = YOUR_SECRET_HERE, "password");
                }
            }
        }
        return new String[]{
                username == null ? "" : username.trim(),
                password == null ? "" : password.trim()
        };
    }

    private static String extractJsonString(String json, String key) {
        Pattern p = Pattern.compile("\"" + Pattern.quote(key) + "\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\"");
        Matcher m = p.matcher(json);
        if (m.find()) {
            return m.group(1).replace("\\\"", "\"").replace("\\\\", "\\");
        }
        return "";
    }

    public static String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    public static String buildUsersJsonArray() {
        List<User> list = getAllUsers();
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < list.size(); i++) {
            User u = list.get(i);
            if (i > 0) sb.append(",");
            sb.append("{\"id\":").append(u.id)
              .append(",\"username\":\"").append(escapeJson(u.username)).append("\"")
              .append(",\"password\":\"").append(escapeJson(u.password)).append("\"}");
        }
        sb.append("]");
        return sb.toString();
    }
}
