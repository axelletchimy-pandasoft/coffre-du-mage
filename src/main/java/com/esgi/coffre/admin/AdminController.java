package com.esgi.coffre.admin;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * v2 — Admin : la SecurityFilterChain restreint l'acces a ROLE_ADMIN.
 * Le controleur n'a plus a gerer le check d'autorisation manuellement.
 */
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final JdbcTemplate jdbc;
    @Autowired public AdminController(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    @GetMapping("/mages")
    public List<Map<String, Object>> all() {
        return jdbc.queryForList("SELECT id, username, role, created_at FROM mages");
    }
}
