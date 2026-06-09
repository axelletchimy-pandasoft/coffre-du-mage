package com.esgi.coffre.loot;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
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
 * v0 — Controleur des loots VOLONTAIREMENT VULNERABLE.
 *
 *  FAILLE : Pas de verification d'autorisation sur GET /loots/{id}
 *           => n'importe qui peut lire le loot de n'importe qui (IDOR).
 *
 *  Note : ici on utilise deja un parametre lie pour le SELECT (?), donc
 *  ce point est sain ; la faille de SQLi est dans AuthController.
 */
@RestController
@RequestMapping("/api/loots")
public class LootController {

    private final JdbcTemplate jdbc;

    @Autowired
    public LootController(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    private String currentUserId(HttpServletRequest req) {
        if (req.getCookies() == null) return null;
        for (Cookie c : req.getCookies()) {
            if ("userId".equals(c.getName())) return c.getValue();
        }
        return null;
    }

    /** Liste les loots du mage courant (selon le cookie userId). */
    @GetMapping
    public List<Map<String, Object>> mesLoots(HttpServletRequest req) {
        String me = currentUserId(req);
        if (me == null) return List.of();
        return jdbc.queryForList(
            "SELECT id, mage_id, nom, valeur_or, description, created_at " +
            "FROM loots WHERE mage_id = ?::uuid ORDER BY created_at DESC", me);
    }

    /** ⚠ FAILLE IDOR : aucune verification que le loot appartient au mage courant. */
    @GetMapping("/{id}")
    public Map<String, Object> get(@PathVariable String id) {
        return jdbc.queryForMap(
            "SELECT id, mage_id, nom, valeur_or, description, created_at " +
            "FROM loots WHERE id = ?::uuid", id);
    }

    /** Cree un loot rattache au mage courant. */
    @PostMapping
    public Map<String, Object> create(@RequestBody Map<String, Object> body, HttpServletRequest req) {
        String me = currentUserId(req);
        if (me == null) return Map.of("error", "non connecte");
        jdbc.update(
            "INSERT INTO loots (mage_id, nom, valeur_or, description) " +
            "VALUES (?::uuid, ?, ?, ?)",
            me, body.get("nom"), body.get("valeurOr"), body.get("description"));
        return Map.of("ok", true);
    }
}
