package com.ecom.contratevent.commun;

import java.math.BigDecimal;

/**
 * Une ligne de la commande figee : les quantites sont connues des la creation,
 * le prix n'est rempli que par catalogue-service (commande.produit.reservee).
 */
public record LigneCommandePayload(
        Long produitId,
        int quantite,
        BigDecimal prixUnitaire,
        BigDecimal sousTotal
) {
}
