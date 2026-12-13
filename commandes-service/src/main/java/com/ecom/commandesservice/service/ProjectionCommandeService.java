package com.ecom.commandesservice.service;

import com.ecom.commandesservice.enums.StatutCommande;
import com.ecom.commandesservice.projection.CommandeVue;
import com.ecom.commandesservice.projection.CommandeVueRepository;
import com.ecom.commandesservice.projection.LigneCommandeVue;
import com.ecom.contratevent.commun.CommandePayload;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

/** Met à jour le modèle de lecture. */
@Slf4j
@Service
@AllArgsConstructor
public class ProjectionCommandeService {

    private final CommandeVueRepository commandeVueRepository;

    /** Applique un fait à la vue ; un fait moins avancé que l'état courant est ignoré. */
    @Transactional
    public void projeter(CommandePayload payload, StatutCommande statutCible, String motif) {
        CommandeVue vue = commandeVueRepository.verrouiller(payload.id()).orElse(null);
        if (vue != null && statutCible.rang() < vue.getStatut().rang()) {
            log.debug("Fait {} ignoré : la vue est déjà en {}", statutCible, vue.getStatut());
            return;
        }
        if (vue == null) {
            vue = new CommandeVue();
            vue.setCommandeId(payload.id());
        }

        vue.setClientId(payload.clientId());
        vue.setIdempotencyKey(payload.idempotencyKey());
        if (payload.clientName() != null) {
            vue.setClientName(payload.clientName());
        }
        if (payload.emailClient() != null) {
            vue.setClientEmail(payload.emailClient());
        }
        if (payload.dateCommande() != null) {
            vue.setDateCommande(Date.from(payload.dateCommande()));
        }
        vue.setStatut(statutCible);
        if (motif != null) {
            vue.setMotifAnnulation(motif);
        }
        if (payload.prixTotal() != null) {
            vue.setPrixTotal(payload.prixTotal());
        }

        vue.getLignesCommande().clear();
        if (payload.lignesCommande() != null) {
            for (CommandePayload.LigneCommandePayload ligne : payload.lignesCommande()) {
                LigneCommandeVue vl = new LigneCommandeVue();
                vl.setCommandeVue(vue);
                vl.setProduitId(ligne.produitId());
                vl.setQuantite(ligne.quantite());
                vl.setPrixUnitaire(ligne.prixUnitaire());
                vl.setSousTotal(ligne.sousTotal());
                vl.setProduitNom(ligne.nom());
                vl.setProduitDescription(ligne.description());
                vl.setProduitsku(ligne.sku());
                vue.getLignesCommande().add(vl);
            }
        }

        commandeVueRepository.save(vue);
    }
}
