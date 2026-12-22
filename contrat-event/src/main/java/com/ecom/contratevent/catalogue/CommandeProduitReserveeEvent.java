package com.ecom.contratevent.catalogue;

import com.ecom.contratevent.commun.CommandePayload;
import com.ecom.contratevent.commun.EnvelopeEvenement;

import java.util.UUID;

/** Publie par catalogue-service (payload enrichi des prix) : consomme par commandes-service. */
public record CommandeProduitReserveeEvent(
        UUID eventId, int eventVersion, String occurredAt,
        String correlationId, UUID causationId,
        CommandePayload commande, Long reservationId
) implements EnvelopeEvenement {

    public static CommandeProduitReserveeEvent depuis(EnvelopeEvenement source, CommandePayload commande, Long reservationId) {
        return new CommandeProduitReserveeEvent(
                EnvelopeEvenement.occurrence(), 1, EnvelopeEvenement.maintenant(),
                source.correlationId(), source.eventId(), commande, reservationId);
    }
}
