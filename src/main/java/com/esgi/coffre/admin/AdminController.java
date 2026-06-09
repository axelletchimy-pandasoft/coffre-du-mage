package com.esgi.coffre.admin;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * v0 — Endpoint d'administration VOLONTAIREMENT OUVERT.
 *
 *  FAILLE : Aucun controle d'authentification ni d'autorisation.
 *           Renvoie en plus les mots de passe (en clair, vu init.sql).
 *           Essai : curl http://localhost:8080/api/admin/mages
 */
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final JdbcTemplate jdbc;

    @Autowired
    public AdminController(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    @GetMapping("/mages")
    public List<Map<String, Object>> all() {
        return jdbc.queryForList("SELECT id, username, password, role FROM mages");
    }
}
