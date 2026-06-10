package com.esgi.coffre.auth;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * v2 — Login : verifie le mot de passe (bcrypt) puis renvoie un JWT signe.
 * Le front stocke le JWT (en memoire / sessionStorage), l'envoie en
 * Authorization: Bearer <token> sur chaque requete suivante.
 */
@RestController
@RequestMapping("/api")
public class AuthController {

    private final JdbcTemplate jdbc;
    private final BCryptPasswordEncoder encoder;
    private final JwtService jwtService;

    @Autowired
    public AuthController(JdbcTemplate jdbc, BCryptPasswordEncoder encoder, JwtService jwtService) {
        this.jdbc = jdbc; this.encoder = encoder; this.jwtService = jwtService;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> body) {
        String u = body.get("username");
        String p = body.get("password");
        if (u == null || p == null)
            return ResponseEntity.badRequest().body(Map.of("error","champs requis"));

        Map<String, Object> row;
        try {
            row = jdbc.queryForMap(
                "SELECT id, username, role, password FROM mages WHERE username = ?", u);
        } catch (EmptyResultDataAccessException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error","identifiants invalides"));
        }
        if (!encoder.matches(p, (String) row.get("password")))
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error","identifiants invalides"));

        String token = jwtService.emettre(row.get("id").toString(), (String) row.get("role"));
        return ResponseEntity.ok(Map.of(
            "token", token,
            "id", row.get("id"),
            "username", row.get("username"),
            "role", row.get("role")));
    }
}
