package com.esgi.coffre.model;

import java.time.LocalDateTime;
import java.util.UUID;

/** Un mage utilisateur du coffre. */
public class Mage {
    public UUID id;
    public String username;
    public String password;   // v0 : en clair (faille)
    public String role;       // MAGE | ADMIN
    public LocalDateTime createdAt;
}
