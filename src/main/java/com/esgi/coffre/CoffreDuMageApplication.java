package com.esgi.coffre;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Point d'entree de l'application "Le Coffre du Mage".
 * Lancer :  mvn spring-boot:run
 */
@SpringBootApplication
public class CoffreDuMageApplication {
    public static void main(String[] args) {
        SpringApplication.run(CoffreDuMageApplication.class, args);
    }
}
