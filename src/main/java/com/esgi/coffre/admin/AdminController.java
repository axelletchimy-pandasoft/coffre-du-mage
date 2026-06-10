package com.esgi.coffre.admin;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * v1 — Admin patche :
 *  - exige une session valide,
 *  - exige le role ADMIN,
 *  - n'expose plus le mot de passe.
 */
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final JdbcTemplate jdbc;
    @Autowired public AdminController(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    private String currentUserId(HttpServletRequest req) {
        if (req.getCookies() == null) return null;
        for (Cookie c : req.getCookies()) if ("userId".equals(c.getName())) return c.getValue();
        return null;
    }

    @GetMapping("/mages")
    public Object all(HttpServletRequest req, HttpServletResponse resp) {
        String me = currentUserId(req);
        if (me == null) { resp.setStatus(401); return Map.of("error","non connecte"); }
        try {
            String role = jdbc.queryForObject(
                "SELECT role FROM mages WHERE id = ?::uuid", String.class, me);
            if (!"ADMIN".equals(role)) {
                resp.setStatus(403); return Map.of("error","admin uniquement");
            }
        } catch (EmptyResultDataAccessException e) {
            resp.setStatus(401); return Map.of("error","session invalide");
        }
        // PATCH : on n'expose JAMAIS le mot de passe
        return jdbc.queryForList("SELECT id, username, role, created_at FROM mages");
    }
}
