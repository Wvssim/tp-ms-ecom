package com.ecom.contratevent.commun;

import java.math.BigDecimal;
import java.util.List;

/**
 * La charge metier qui voyage dans les sept evenements : la commande figee,
 * enrichie progressivement au fil du flux (Sec.4.4). Un service ne prend
 * jamais la donnee d'un autre : il la recoit par le flux et la recopie
 * (copie immuable, jamais de setter).
 * dateCommande est une String ISO-8601 (comme EnvelopeEvenement.occurredAt) :
 * un type qui ne depend d'aucun module Jackson additionnel cote consommateur.
 */
public record CommandePayload(
        Long id,
        Long clientId,
        String emailClient,
        String dateCommande,
        List<LigneCommandePayload> lignesCommande,
        BigDecimal prixTotal,
        String statut
) {

    /** Copie immuable avec un e-mail renseigne (client.validee). */
    public CommandePayload avecEmailClient(String email) {
        return new CommandePayload(id, clientId, email, dateCommande, lignesCommande, prixTotal, statut);
    }

    /** Copie immuable avec les lignes et le prix total figes par catalogue (produit.reservee). */
    public CommandePayload avecLignesEtPrixTotal(List<LigneCommandePayload> nouvellesLignes, BigDecimal nouveauPrixTotal) {
        return new CommandePayload(id, clientId, emailClient, dateCommande, nouvellesLignes, nouveauPrixTotal, statut);
    }

    /** Copie immuable avec le statut au moment de la publication. */
    public CommandePayload avecStatut(String nouveauStatut) {
        return new CommandePayload(id, clientId, emailClient, dateCommande, lignesCommande, prixTotal, nouveauStatut);
    }
}
