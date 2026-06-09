package com.esgi.coffre.model;

import java.time.LocalDateTime;
import java.util.UUID;

/** Un butin (loot) appartenant a un mage. */
public class Loot {
    public UUID id;
    public UUID mageId;
    public String nom;
    public int valeurOr;
    public String description;
    public LocalDateTime createdAt;
}
