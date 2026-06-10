# Coffre du Mage — TP sécurité (ESGI B2)

> Une application web qui garde le loot des mages. Au fil des paliers,
> on attaque sa version vulnérable puis on la durcit jusqu'à une version
> sécurisée selon les règles de l'art (OIDC + Keycloak).

## Paliers (commits + tags)
- `v0` — version **vulnérable** (SQL injection, mots de passe en clair, IDOR).
- `v1` — code patché (PreparedStatement, BCrypt, contrôles d'autorisation).
- `v2` — JWT + CORS + Spring Security stateless.
- `v3` — OIDC via Keycloak (Spring Security Resource Server). **Vous êtes ici.**
- `v1` — code patché (PreparedStatement, BCrypt, contrôles d'autorisation).
- `v2` — JWT + CORS + cookies sécurisés.
- `v3` — OIDC via Keycloak (Spring Security Resource Server).

Basculer d'un palier à l'autre :
```bash
git checkout v0      # ou v1 / v2 / v3
```

## Démarrer
```bash
docker compose up -d            # PostgreSQL local + schéma + données démo
mvn spring-boot:run             # lance le coffre sur http://localhost:8080
```

## Endpoints v0
- `POST /api/login` — body JSON `{"username":"...","password":"..."}` — pose un cookie `userId`.
- `GET  /api/loots` — liste mes loots (selon le cookie `userId`).
- `GET  /api/loots/{id}` — détail d'un loot (⚠ aucune vérification).
- `POST /api/loots` — ajoute un loot.
- `GET  /api/admin/mages` — liste TOUS les mages avec mots de passe (⚠).

## Comptes de démo (mots de passe en clair, à pirater au Bloc 1)
| Mage       | Mot de passe | Rôle  |
|------------|--------------|-------|
| gandalf    | mithrandir   | MAGE  |
| saroumane  | palantir     | MAGE  |
| archimage  | admin42      | ADMIN |


## Obtenir un token (v3, via Keycloak)
```bash
TOKEN=$(curl -s -X POST http://localhost:8081/realms/coffre-du-mage/protocol/openid-connect/token \
  -d 'grant_type=password' -d 'client_id=coffre-front' \
  -d 'username=gandalf' -d 'password=mithrandir' | jq -r .access_token)
curl http://localhost:8080/api/loots -H "Authorization: Bearer $TOKEN"
```
