package com.office.ems.servlet;

import com.google.gson.Gson;
import com.office.ems.dao.EmployeeRecordDao;
import com.office.ems.model.EmployeeRecord;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.BufferedReader;
import java.io.IOException;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

@WebServlet(urlPatterns = "/api/employees")
public class EmployeeServlet extends HttpServlet {
    private final Gson gson = new Gson();
    private final EmployeeRecordDao dao = new EmployeeRecordDao();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        setJson(resp);
        try {
            EmployeeRecord r = parse(req);
            validate(r);
            EmployeeRecord saved = dao.upsert(r);
            resp.getWriter().write(gson.toJson(saved));
        } catch (IllegalArgumentException ex) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            msg(resp, ex.getMessage());
        } catch (SQLException ex) {
            resp.setStatus(HttpServletResponse.SC_CONFLICT);
            msg(resp, "Unable to save employee");
        } catch (Exception ex) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            msg(resp, "Database/server error: " + ex.getMessage());
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        setJson(resp);
        try {
            String empId = req.getParameter("empId");
            String name = req.getParameter("name");
            if (empId != null && !empId.isBlank()) {
                EmployeeRecord one = dao.getOneByEmpId(empId.trim());
                resp.getWriter().write(gson.toJson(one == null ? new EmployeeRecord[]{} : new EmployeeRecord[]{one}));
                return;
            }
            if (name != null && !name.isBlank()) {
                resp.getWriter().write(gson.toJson(dao.getByName(name.trim())));
                return;
            }
            resp.getWriter().write(gson.toJson(dao.getAll()));
        } catch (SQLException ex) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            msg(resp, "Unable to retrieve data");
        } catch (Exception ex) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            msg(resp, "Database/server error: " + ex.getMessage());
        }
    }

    private EmployeeRecord parse(HttpServletRequest req) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = req.getReader()) {
            String line;
            while ((line = reader.readLine()) != null) sb.append(line);
        }
        if (sb.isEmpty()) throw new IllegalArgumentException("Request body required");
        EmployeeRecord r = gson.fromJson(sb.toString(), EmployeeRecord.class);
        if (r == null) throw new IllegalArgumentException("Invalid payload");
        return r;
    }

    private void validate(EmployeeRecord r) {
        if (blank(r.getEmpId()) || blank(r.getName()) || blank(r.getRole()) || blank(r.getDateOfBirth()) ||
            blank(r.getAddress()) || blank(r.getProjectHandled())) {
            throw new IllegalArgumentException("empId, name, role, dob, address and projectHandled are required");
        }
        if (r.getSalary() < 0) throw new IllegalArgumentException("salary cannot be negative");
    }

    private boolean blank(String s) { return s == null || s.trim().isEmpty(); }

    private void setJson(HttpServletResponse resp) {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
    }

    private void msg(HttpServletResponse resp, String text) throws IOException {
        Map<String, String> m = new HashMap<>();
        m.put("message", text);
        resp.getWriter().write(gson.toJson(m));
    }
}
