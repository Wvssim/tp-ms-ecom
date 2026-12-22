package com.ecom.contratevent.commun;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

/**
 * Les cinq champs imposes que porte chaque evenement de la saga.
 * Implementee par chaque record d'evenement (les noms des composants du record
 * correspondent aux methodes de l'interface).
 */
public interface EnvelopeEvenement {
    UUID eventId();
    int eventVersion();
    String occurredAt();
    String correlationId();
    UUID causationId();

    static UUID occurrence() {
        return UUID.randomUUID();
    }

    /** Date UTC, ISO-8601, sans fraction de seconde. */
    static String maintenant() {
        return Instant.now().truncatedTo(ChronoUnit.SECONDS).toString();
    }
}
