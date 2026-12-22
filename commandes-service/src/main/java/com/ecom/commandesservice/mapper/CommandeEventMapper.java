package com.ecom.commandesservice.mapper;

import com.ecom.commandesservice.entite.Commande;
import com.ecom.commandesservice.entite.LigneCommande;
import com.ecom.contratevent.commun.CommandePayload;
import com.ecom.contratevent.commun.LigneCommandePayload;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;

/**
 * LIVRABLE V8.0 Sec.8.4 : point unique de tout le projet qui transforme l'entite Commande
 * (@Entity, connue seulement ici) en CommandePayload (contrat pur, connu de tous les
 * services). Trois pieges geres explicitement : l'enum statut converti en String, la
 * Date convertie en Instant (null possible avant la creation), les lignes mappees une a une.
 */
@Component
public class CommandeEventMapper {

    public CommandePayload versPayload(Commande commande) {
        List<LigneCommandePayload> lignes = commande.getLignesCommande().stream()
                .map(this::versLignePayload)
                .toList();
        Instant dateCommande = commande.getDateCommande() == null ? null : commande.getDateCommande().toInstant();
        String statut = commande.getStatut() == null ? null : commande.getStatut().name();
        return new CommandePayload(
                commande.getId(),
                commande.getClientId(),
                commande.getEmailClient(),
                dateCommande,
                lignes,
                commande.getPrixTotal(),
                statut
        );
    }

    private LigneCommandePayload versLignePayload(LigneCommande ligne) {
        return new LigneCommandePayload(
                ligne.getProduitId(),
                ligne.getQuantite(),
                ligne.getPrixUnitaire(),
                ligne.getSousTotal()
        );
    }
}
