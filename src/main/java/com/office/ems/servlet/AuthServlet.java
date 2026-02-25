package com.office.ems.servlet;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.office.ems.dao.UserAccountDao;
import com.office.ems.model.UserAccount;
import com.office.ems.util.PasswordUtil;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.BufferedReader;
import java.io.IOException;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

@WebServlet(urlPatterns = {"/api/auth/signup", "/api/auth/signin"})
public class AuthServlet extends HttpServlet {
    private final Gson gson = new Gson();
    private final UserAccountDao dao = new UserAccountDao();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        setJson(resp);
        String path = req.getServletPath();

        try {
            JsonObject body = readBody(req);
            if ("/api/auth/signup".equals(path)) {
                signup(body, resp);
                return;
            }
            if ("/api/auth/signin".equals(path)) {
                signin(body, resp);
                return;
            }
            resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
            message(resp, "Route not found");
        } catch (IllegalArgumentException ex) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            message(resp, ex.getMessage());
        } catch (SQLException ex) {
            int code = ex.getErrorCode();
            String state = ex.getSQLState();
            if (code == 1062 || "23000".equals(state)) {
                resp.setStatus(HttpServletResponse.SC_CONFLICT);
                message(resp, "Email or empId already exists");
            } else {
                resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                message(resp, "Database error: " + ex.getMessage());
            }
        } catch (Exception ex) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            message(resp, "Database/server error: " + ex.getMessage());
        }
    }

    private void signup(JsonObject body, HttpServletResponse resp) throws SQLException, IOException {
        String email = required(body, "email").toLowerCase();
        String empId = required(body, "empId");
        if (!email.endsWith("@gmail.com")) {
            throw new IllegalArgumentException("Email must end with @gmail.com");
        }
        if (dao.findByEmail(email) != null) {
            throw new IllegalArgumentException("Email already exists");
        }
        if (dao.findByEmpId(empId) != null) {
            throw new IllegalArgumentException("empId already exists");
        }

        UserAccount user = new UserAccount();
        user.setFullName(required(body, "fullName"));
        user.setEmail(email);
        user.setPassword(PasswordUtil.hash(required(body, "password")));
        user.setDateOfBirth(required(body, "dateOfBirth"));
        user.setEmpId(empId);
        user.setAddress(required(body, "address"));
        user.setRole(required(body, "role"));

        dao.create(user);
        resp.setStatus(HttpServletResponse.SC_CREATED);
        message(resp, "created");
    }

    private void signin(JsonObject body, HttpServletResponse resp) throws SQLException, IOException {
        String identifier = required(body, "identifier");
        String password = required(body, "password");

        UserAccount u = dao.findByEmpIdOrName(identifier);
        if (u == null || !u.getPassword().equals(PasswordUtil.hash(password))) {
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            message(resp, "Invalid name/empId or password");
            return;
        }

        dao.logSignin(u.getEmpId(), u.getFullName());
        Map<String, String> out = new HashMap<>();
        out.put("message", "ok");
        out.put("fullName", u.getFullName());
        out.put("empId", u.getEmpId());
        resp.getWriter().write(gson.toJson(out));
    }

    private JsonObject readBody(HttpServletRequest req) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = req.getReader()) {
            String line;
            while ((line = reader.readLine()) != null) sb.append(line);
        }
        if (sb.isEmpty()) throw new IllegalArgumentException("Request body required");
        return gson.fromJson(sb.toString(), JsonObject.class);
    }

    private String required(JsonObject body, String key) {
        if (!body.has(key) || body.get(key).isJsonNull() || body.get(key).getAsString().trim().isEmpty()) {
            throw new IllegalArgumentException(key + " is required");
        }
        return body.get(key).getAsString().trim();
    }

    private void setJson(HttpServletResponse resp) {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
    }

    private void message(HttpServletResponse resp, String text) throws IOException {
        Map<String, String> m = new HashMap<>();
        m.put("message", text);
        resp.getWriter().write(gson.toJson(m));
    }
}
