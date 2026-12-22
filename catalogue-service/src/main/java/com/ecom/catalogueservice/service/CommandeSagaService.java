package com.ecom.catalogueservice.service;

import com.ecom.catalogueservice.entite.Produit;
import com.ecom.catalogueservice.exception.StockInsuffisantException;
import com.ecom.catalogueservice.messaging.CommandeEventPublisher;
import com.ecom.catalogueservice.repository.ProduitRepository;
import com.ecom.catalogueservice.entite.Reservation;
import com.ecom.contratevent.client.CommandeClientValideeEvent;
import com.ecom.contratevent.commande.CommandeAnnuleeEvent;
import com.ecom.contratevent.commun.CommandePayload;
import com.ecom.contratevent.commun.LigneCommandePayload;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

/**
 * LIVRABLE V8.0 Sec.7 : reaction de catalogue-service aux faits recus. La reservation
 * (ou sa liberation) est deja validee (commit) par ReservationService avant toute
 * publication : pas besoin d'afterCommit ici, l'appel transactionnel est termine.
 */
@Service
@Slf4j
public class CommandeSagaService {

    private final ReservationService reservationService;
    private final ProduitRepository produitRepository;
    private final CommandeEventPublisher commandeEventPublisher;

    public CommandeSagaService(ReservationService reservationService,
                               ProduitRepository produitRepository,
                               CommandeEventPublisher commandeEventPublisher) {
        this.reservationService = reservationService;
        this.produitRepository = produitRepository;
        this.commandeEventPublisher = commandeEventPublisher;
    }

    public void traiterClientValidee(CommandeClientValideeEvent event) {
        CommandePayload commande = event.commande();
        try {
            Reservation reservation = reservationService.reserver(commande.id(), commande.lignesCommande());
            List<LigneCommandePayload> lignesEnrichies = enrichirPrix(commande.lignesCommande());
            BigDecimal prixTotal = lignesEnrichies.stream()
                    .map(LigneCommandePayload::sousTotal)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            CommandePayload payloadEnrichi = commande.avecLignesEtPrixTotal(lignesEnrichies, prixTotal);
            commandeEventPublisher.publierProduitReservee(event, payloadEnrichi, reservation.getId());
        } catch (StockInsuffisantException ex) {
            log.info("[Saga] Stock insuffisant pour commandeId={} : {}", commande.id(), ex.getMessage());
            commandeEventPublisher.publierProduitRefusee(event, commande, "stock_insuffisant");
        }
    }

    public void traiterAnnulation(CommandeAnnuleeEvent event) {
        reservationService.liberer(event.commande().id());
    }

    private List<LigneCommandePayload> enrichirPrix(List<LigneCommandePayload> lignes) {
        return lignes.stream()
                .map(ligne -> {
                    Produit produit = produitRepository.findById(ligne.produitId()).orElseThrow();
                    BigDecimal sousTotal = produit.getPrix().multiply(BigDecimal.valueOf(ligne.quantite()));
                    return new LigneCommandePayload(ligne.produitId(), ligne.quantite(), produit.getPrix(), sousTotal);
                })
                .toList();
    }
}
