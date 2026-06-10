package com.esgi.coffre.loot;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * v1 — Loots patches : on verifie que le mage courant est bien proprietaire.
 *
 *  PATCH : GET /loots/{id} renvoie 403 si le loot n'appartient pas a l'appelant.
 */
@RestController
@RequestMapping("/api/loots")
public class LootController {

    private final JdbcTemplate jdbc;

    @Autowired
    public LootController(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    private String currentUserId(HttpServletRequest req) {
        if (req.getCookies() == null) return null;
        for (Cookie c : req.getCookies()) if ("userId".equals(c.getName())) return c.getValue();
        return null;
    }

    @GetMapping
    public Object mesLoots(HttpServletRequest req, HttpServletResponse resp) {
        String me = currentUserId(req);
        if (me == null) { resp.setStatus(401); return List.of(); }
        return jdbc.queryForList(
            "SELECT id, mage_id, nom, valeur_or, description, created_at " +
            "FROM loots WHERE mage_id = ?::uuid ORDER BY created_at DESC", me);
    }

    @GetMapping("/{id}")
    public Object get(@PathVariable String id, HttpServletRequest req, HttpServletResponse resp) {
        String me = currentUserId(req);
        if (me == null) { resp.setStatus(401); return Map.of("error","non connecte"); }
        try {
            Map<String, Object> row = jdbc.queryForMap(
                "SELECT id, mage_id, nom, valeur_or, description, created_at " +
                "FROM loots WHERE id = ?::uuid", id);
            // PATCH : controle d'autorisation
            if (!me.equals(row.get("mage_id").toString())) {
                resp.setStatus(403); return Map.of("error","ce loot ne vous appartient pas");
            }
            return row;
        } catch (EmptyResultDataAccessException e) {
            resp.setStatus(404); return Map.of("error","introuvable");
        }
    }

    @PostMapping
    public Map<String, Object> create(@RequestBody Map<String, Object> body,
                                      HttpServletRequest req, HttpServletResponse resp) {
        String me = currentUserId(req);
        if (me == null) { resp.setStatus(401); return Map.of("error","non connecte"); }
        jdbc.update(
            "INSERT INTO loots (mage_id, nom, valeur_or, description) VALUES (?::uuid, ?, ?, ?)",
            me, body.get("nom"), body.get("valeurOr"), body.get("description"));
        return Map.of("ok", true);
    }
}
