package com.ecom.contratevent.commande;

import com.ecom.contratevent.commun.CommandePayload;
import com.ecom.contratevent.commun.EnvelopeEvenement;

import java.util.UUID;

/**
 * Publie par commandes-service sur un refus client ou produit : consomme par
 * catalogue-service (compensation, Sec.6) ; jamais republie par commandes-service
 * lui-meme pour la transition CONFIRMEE -> ANNULEE (Sec.6, pas d'auto-alimentation).
 */
public record CommandeAnnuleeEvent(
        UUID eventId, int eventVersion, String occurredAt,
        String correlationId, UUID causationId,
        CommandePayload commande, String motif
) implements EnvelopeEvenement {

    public static CommandeAnnuleeEvent depuis(EnvelopeEvenement source, CommandePayload commande, String motif) {
        return new CommandeAnnuleeEvent(
                EnvelopeEvenement.occurrence(), 1, EnvelopeEvenement.maintenant(),
                source.correlationId(), source.eventId(), commande, motif);
    }
}
