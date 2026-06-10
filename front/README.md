# Front du Coffre du Mage

Page de TP : login, listing des loots, **playground JWT** (décodage + forge).

## Lancer (sur un port différent de 8080 → CORS s'active)
```bash
cd front
python3 -m http.server 5500
# ouvre http://localhost:5500
```

## Modes
- **v0/v1/v2** — `Mode = backend /api/login` : appelle `POST http://localhost:8080/api/login`.
- **v3** — `Mode = Keycloak` : appelle `POST http://localhost:8081/realms/coffre-du-mage/protocol/openid-connect/token`.

## Playground JWT (Bloc 2)
1. Connecte-toi → un JWT est dans « Token courant ».
2. Section 3 : « Décoder » montre header + payload + signature.
3. Modifie un champ du payload (ex. `"role":"ADMIN"`), « Forger », « Utiliser ce token ».
4. Section 2 : « Charger mes loots » → 401, la signature ne correspond plus.
