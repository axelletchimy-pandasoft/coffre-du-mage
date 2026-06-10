package com.esgi.coffre.loot;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * v2 — Loots : on lit l'identite du mage depuis le SecurityContext (pose par JwtAuthFilter).
 */
@RestController
@RequestMapping("/api/loots")
public class LootController {

    private final JdbcTemplate jdbc;
    @Autowired public LootController(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    private String me() {
        Authentication a = SecurityContextHolder.getContext().getAuthentication();
        return a == null ? null : a.getName();
    }

    @GetMapping
    public Object mesLoots() {
        String me = me();
        return jdbc.queryForList(
            "SELECT id, mage_id, nom, valeur_or, description, created_at " +
            "FROM loots WHERE mage_id = ?::uuid ORDER BY created_at DESC", me);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> get(@PathVariable String id) {
        String me = me();
        try {
            Map<String, Object> row = jdbc.queryForMap(
                "SELECT id, mage_id, nom, valeur_or, description, created_at " +
                "FROM loots WHERE id = ?::uuid", id);
            if (!me.equals(row.get("mage_id").toString()))
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error","ce loot ne vous appartient pas"));
            return ResponseEntity.ok(row);
        } catch (EmptyResultDataAccessException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error","introuvable"));
        }
    }

    @PostMapping
    public Map<String, Object> create(@RequestBody Map<String, Object> body) {
        String me = me();
        jdbc.update(
            "INSERT INTO loots (mage_id, nom, valeur_or, description) VALUES (?::uuid, ?, ?, ?)",
            me, body.get("nom"), body.get("valeurOr"), body.get("description"));
        return Map.of("ok", true);
    }
}
