package com.esgi.coffre.auth;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * v0 — Controleur d'authentification VOLONTAIREMENT VULNERABLE.
 *
 *  FAILLE 1 : Injection SQL (concatenation de la requete avec les entrees utilisateur).
 *  FAILLE 2 : Comparaison de mot de passe en clair (cf. db/init.sql).
 *  FAILLE 3 : "Session" = un simple cookie userId, lisible et modifiable cote client.
 */
@RestController
@RequestMapping("/api")
public class AuthController {

    private final JdbcTemplate jdbc;

    @Autowired
    public AuthController(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    @PostMapping("/login")
    public Object login(@RequestBody Map<String, String> body, HttpServletResponse resp) {
        String u = body.get("username");
        String p = body.get("password");

        // ⚠ FAILLE v0 : la requete est CONSTRUITE par concatenation.
        //   Essai d'attaque : { "username": "' OR '1'='1' --", "password": "x" }
        String sql = "SELECT id, username, role FROM mages "
                   + "WHERE username='" + u + "' AND password='" + p + "'";

        List<Map<String, Object>> rows = jdbc.queryForList(sql);
        if (rows.isEmpty()) {
            resp.setStatus(401);
            return Map.of("error", "identifiants invalides");
        }
        Map<String, Object> row = rows.get(0);

        // ⚠ "Session" en cookie nu (modifiable cote client).
        Cookie c = new Cookie("userId", row.get("id").toString());
        c.setPath("/");
        resp.addCookie(c);
        return Map.of("id", row.get("id"), "username", row.get("username"), "role", row.get("role"));
    }
}
