package com.ecom.contratevent.commun;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/** Snapshot de la commande, enrichi au fil de la saga ; le statut est celui de l'émission. */
public record CommandePayload(
        Long id,
        Long clientId,
        String idempotencyKey,
        String clientName,
        String emailClient,
        Instant dateCommande,
        List<LigneCommandePayload> lignesCommande,
        BigDecimal prixTotal,
        String statut
) {

    /** Ligne enrichie par catalogue-service : prix et libellé figés. */
    public record LigneCommandePayload(
            Long produitId,
            int quantite,
            BigDecimal prixUnitaire,
            BigDecimal sousTotal,
            String nom,
            String description,
            String sku
    ) {}

    /** Copie immuable avec un autre statut. */
    public CommandePayload avecStatut(String nouveauStatut) {
        return new CommandePayload(
                id, clientId, idempotencyKey, clientName, emailClient, dateCommande,
                lignesCommande, prixTotal, nouveauStatut);
    }

    /** Copie immuable avec le nom et l'e-mail figés par clients-service. */
    public CommandePayload avecClient(String nom, String email) {
        return new CommandePayload(
                id, clientId, idempotencyKey, nom, email, dateCommande,
                lignesCommande, prixTotal, statut);
    }

    /** Copie immuable avec les prix et libellés figés par catalogue-service. */
    public CommandePayload avecPrix(List<LigneCommandePayload> lignes, BigDecimal total) {
        return new CommandePayload(
                id, clientId, idempotencyKey, clientName, emailClient, dateCommande,
                lignes, total, statut);
    }
}