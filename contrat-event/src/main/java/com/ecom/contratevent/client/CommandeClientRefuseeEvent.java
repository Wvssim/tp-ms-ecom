package com.ecom.contratevent.client;

import com.ecom.contratevent.commun.CommandePayload;
import com.ecom.contratevent.commun.EnvelopeEvenement;

import java.util.UUID;

/** Clients-service publie le refus du client. */
public record CommandeClientRefuseeEvent(
        UUID eventId, int eventVersion, String occurredAt,
        String correlationId, UUID causationId,
        CommandePayload commande,
        String motif
) implements EnvelopeEvenement {

    public static CommandeClientRefuseeEvent depuis(EnvelopeEvenement source,
                                                    CommandePayload commande,
                                                    String motif) {
        return new CommandeClientRefuseeEvent(
                EnvelopeEvenement.occurrence(), 1, EnvelopeEvenement.maintenant(),
                source.correlationId(), source.eventId(), commande, motif
        );
    }
}
