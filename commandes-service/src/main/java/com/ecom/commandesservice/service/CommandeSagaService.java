package com.ecom.commandesservice.service;

import com.ecom.commandesservice.entite.Commande;
import com.ecom.commandesservice.entite.LigneCommande;
import com.ecom.commandesservice.enums.StatutCommande;
import com.ecom.commandesservice.messaging.CommandeEventPublisher;
import com.ecom.commandesservice.repository.CommandeRepository;
import com.ecom.commandesservice.util.TransactionUtils;
import com.ecom.contratevent.catalogue.CommandeProduitRefuseeEvent;
import com.ecom.contratevent.catalogue.CommandeProduitReserveeEvent;
import com.ecom.contratevent.client.CommandeClientRefuseeEvent;
import com.ecom.contratevent.client.CommandeClientValideeEvent;
import com.ecom.contratevent.commande.CommandeAnnuleeEvent;
import com.ecom.contratevent.commun.LigneCommandePayload;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * LIVRABLE V8.0 Sec.7 : reaction de commandes-service aux cinq faits recus. Chaque methode
 * applique la transition conditionnelle (Sec.5) avant toute autre logique, puis publie
 * apres le commit (sauf sur commande.annulee, Sec.6 : aucune republication).
 */
@Service
@Slf4j
public class CommandeSagaService {

    private final CommandeRepository commandeRepository;
    private final CommandeEventPublisher commandeEventPublisher;

    public CommandeSagaService(CommandeRepository commandeRepository, CommandeEventPublisher commandeEventPublisher) {
        this.commandeRepository = commandeRepository;
        this.commandeEventPublisher = commandeEventPublisher;
    }

    @Transactional
    public void traiterClientValidee(CommandeClientValideeEvent event) {
        Long id = event.commande().id();
        int lignesModifiees = commandeRepository.miseAJourStatutSiAttendu(
                id, StatutCommande.EN_ATTENTE_STOCK, List.of(StatutCommande.EN_ATTENTE_CLIENT));
        if (lignesModifiees == 0) {
            log.info("[Saga] commande.client.validee ignore (rejeu ou tardif) : commandeId={}", id);
            return;
        }
        Commande commande = commandeRepository.findById(id).orElseThrow();
        commande.setEmailClient(event.commande().emailClient());
        commandeRepository.save(commande);
    }

    @Transactional
    public void traiterClientRefusee(CommandeClientRefuseeEvent event) {
        Long id = event.commande().id();
        int lignesModifiees = commandeRepository.miseAJourStatutSiAttendu(
                id, StatutCommande.ANNULEE, List.of(StatutCommande.EN_ATTENTE_CLIENT));
        if (lignesModifiees == 0) {
            log.info("[Saga] commande.client.refusee ignore (rejeu ou tardif) : commandeId={}", id);
            return;
        }
        Commande commande = commandeRepository.findById(id).orElseThrow();
        TransactionUtils.afterCommit(() -> commandeEventPublisher.publierAnnulee(event, commande, "client_refuse"));
    }

    @Transactional
    public void traiterProduitReservee(CommandeProduitReserveeEvent event) {
        Long id = event.commande().id();
        int lignesModifiees = commandeRepository.miseAJourStatutSiAttendu(
                id, StatutCommande.CONFIRMEE,
                List.of(StatutCommande.EN_ATTENTE_CLIENT, StatutCommande.EN_ATTENTE_STOCK));
        if (lignesModifiees == 0) {
            log.info("[Saga] commande.produit.reservee ignore (rejeu ou tardif) : commandeId={}", id);
            return;
        }
        Commande commande = commandeRepository.findById(id).orElseThrow();
        appliquerPrix(commande, event.commande().lignesCommande());
        commande.setPrixTotal(event.commande().prixTotal());
        commandeRepository.save(commande);
        TransactionUtils.afterCommit(() -> commandeEventPublisher.publierConfirmee(event, commande));
    }

    @Transactional
    public void traiterProduitRefusee(CommandeProduitRefuseeEvent event) {
        Long id = event.commande().id();
        int lignesModifiees = commandeRepository.miseAJourStatutSiAttendu(
                id, StatutCommande.ANNULEE,
                List.of(StatutCommande.EN_ATTENTE_CLIENT, StatutCommande.EN_ATTENTE_STOCK));
        if (lignesModifiees == 0) {
            log.info("[Saga] commande.produit.refusee ignore (rejeu ou tardif) : commandeId={}", id);
            return;
        }
        Commande commande = commandeRepository.findById(id).orElseThrow();
        TransactionUtils.afterCommit(() -> commandeEventPublisher.publierAnnulee(event, commande, event.motif()));
    }

    /**
     * LIVRABLE V8.0 Sec.6 : fait recu en entree, jamais republie (pas d'auto-alimentation).
     * Permet aussi une annulation externe (test 4) d'une commande EN_ATTENTE_STOCK ou CONFIRMEE.
     */
    @Transactional
    public void traiterAnnulation(CommandeAnnuleeEvent event) {
        Long id = event.commande().id();
        int lignesModifiees = commandeRepository.miseAJourStatutSiAttendu(
                id, StatutCommande.ANNULEE,
                List.of(StatutCommande.EN_ATTENTE_STOCK, StatutCommande.CONFIRMEE));
        if (lignesModifiees == 0) {
            log.info("[Saga] commande.annulee ignore (deja annulee, rejeu ou tardif) : commandeId={}", id);
        }
    }

    private void appliquerPrix(Commande commande, List<LigneCommandePayload> lignesPayload) {
        for (LigneCommande ligne : commande.getLignesCommande()) {
            Optional<LigneCommandePayload> payload = lignesPayload.stream()
                    .filter(l -> l.produitId().equals(ligne.getProduitId()))
                    .findFirst();
            payload.ifPresent(p -> {
                ligne.setPrixUnitaire(p.prixUnitaire());
                ligne.setSousTotal(p.sousTotal());
            });
        }
    }
}
