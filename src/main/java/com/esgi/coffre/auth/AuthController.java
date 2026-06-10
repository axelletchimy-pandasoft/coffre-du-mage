package com.esgi.coffre.auth;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * v1 — Controleur d'authentification PATCHE.
 *
 *  PATCH 1 : requete parametree (PreparedStatement) -> plus d'injection SQL.
 *  PATCH 2 : le mot de passe est verifie via BCryptPasswordEncoder
 *           (le hash en base est compare au mot de passe saisi).
 *  (Le cookie userId reste pour la v1 ; il sera remplace par un JWT en v2.)
 */
@RestController
@RequestMapping("/api")
public class AuthController {

    private final JdbcTemplate jdbc;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    @Autowired
    public AuthController(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    @PostMapping("/login")
    public Object login(@RequestBody Map<String, String> body, HttpServletResponse resp) {
        String u = body.get("username");
        String p = body.get("password");
        if (u == null || p == null) { resp.setStatus(400); return Map.of("error","champs requis"); }

        Map<String, Object> row;
        try {
            // PATCH : parametre lie, plus de concatenation
            row = jdbc.queryForMap(
                "SELECT id, username, role, password FROM mages WHERE username = ?", u);
        } catch (EmptyResultDataAccessException e) {
            resp.setStatus(401); return Map.of("error","identifiants invalides");
        }

        // PATCH : verification bcrypt (le hash en base est verifie contre le mdp envoye)
        if (!encoder.matches(p, (String) row.get("password"))) {
            resp.setStatus(401); return Map.of("error","identifiants invalides");
        }

        Cookie c = new Cookie("userId", row.get("id").toString());
        c.setPath("/");
        c.setHttpOnly(true);          // bonus : le JS de la page ne peut plus le lire
        resp.addCookie(c);
        return Map.of("id", row.get("id"), "username", row.get("username"), "role", row.get("role"));
    }
}
