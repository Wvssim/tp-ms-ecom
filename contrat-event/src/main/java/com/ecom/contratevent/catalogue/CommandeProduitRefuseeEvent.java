package com.ecom.contratevent.catalogue;

import com.ecom.contratevent.commun.CommandePayload;
import com.ecom.contratevent.commun.EnvelopeEvenement;

import java.util.UUID;

/** Catalogue-service publie le refus de réservation. */
public record CommandeProduitRefuseeEvent(
        UUID eventId, int eventVersion, String occurredAt,
        String correlationId, UUID causationId,
        CommandePayload commande,
        String motif
) implements EnvelopeEvenement {

    public static CommandeProduitRefuseeEvent depuis(EnvelopeEvenement source,
                                                     CommandePayload commande,
                                                     String motif) {
        return new CommandeProduitRefuseeEvent(
                EnvelopeEvenement.occurrence(), 1, EnvelopeEvenement.maintenant(),
                source.correlationId(), source.eventId(), commande, motif
        );
    }
}
