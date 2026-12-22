package com.ecom.contratevent.commande;

import com.ecom.contratevent.commun.CommandePayload;
import com.ecom.contratevent.commun.EnvelopeEvenement;

import java.util.UUID;

/**
 * Evenement racine de la saga : publie par commandes-service des
 * l'enregistrement de la commande (POST /commandes/new).
 */
public record CommandeCreeeEvent(
        UUID eventId, int eventVersion, String occurredAt,
        String correlationId, UUID causationId,
        CommandePayload commande
) implements EnvelopeEvenement {

    /** Un evenement racine se cree depuis rien : correlationId = idempotencyKey, pas de causationId. */
    public static CommandeCreeeEvent nouveau(CommandePayload commande, String idempotencyKey) {
        return new CommandeCreeeEvent(
                EnvelopeEvenement.occurrence(), 1, EnvelopeEvenement.maintenant(),
                idempotencyKey, null, commande);
    }
}
