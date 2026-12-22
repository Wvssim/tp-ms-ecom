package com.ecom.catalogueservice.service;

import com.ecom.catalogueservice.entite.LigneReservation;
import com.ecom.catalogueservice.entite.Produit;
import com.ecom.catalogueservice.entite.Reservation;
import com.ecom.catalogueservice.enums.StatutReservation;
import com.ecom.catalogueservice.exception.RessourceIntrouvableException;
import com.ecom.catalogueservice.exception.StockInsuffisantException;
import com.ecom.catalogueservice.repository.ProduitRepository;
import com.ecom.catalogueservice.repository.ReservationRepository;
import com.ecom.contratevent.commun.LigneCommandePayload;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * LIVRABLE V8.0 Sec.7 : reservation et liberation du stock, chacune dans une seule
 * transaction. La contrainte d'unicite sur commandeId est la garde d'idempotence qui
 * empeche une double reservation (un rejeu ne redebite pas).
 */
@Service
public class ReservationService {

    private final ProduitRepository produitRepository;
    private final ReservationRepository reservationRepository;

    public ReservationService(ProduitRepository produitRepository, ReservationRepository reservationRepository) {
        this.produitRepository = produitRepository;
        this.reservationRepository = reservationRepository;
    }

    @Transactional
    public Reservation reserver(Long commandeId, List<LigneCommandePayload> lignes) {
        Optional<Reservation> existante = reservationRepository.findByCommandeId(commandeId);
        if (existante.isPresent()) {
            return existante.get();
        }

        Map<Long, Produit> produitsParId = new LinkedHashMap<>();
        for (LigneCommandePayload ligne : lignes) {
            Produit produit = produitRepository.findById(ligne.produitId())
                    .orElseThrow(() -> new RessourceIntrouvableException("Produit introuvable : " + ligne.produitId()));
            if (produit.getQteStock() < ligne.quantite()) {
                throw new StockInsuffisantException();
            }
            produitsParId.put(ligne.produitId(), produit);
        }

        List<LigneReservation> lignesReservation = new ArrayList<>();
        for (LigneCommandePayload ligne : lignes) {
            Produit produit = produitsParId.get(ligne.produitId());
            produit.setQteStock(produit.getQteStock() - ligne.quantite());
            lignesReservation.add(new LigneReservation(ligne.produitId(), ligne.quantite()));
        }

        Reservation reservation = new Reservation();
        reservation.setCommandeId(commandeId);
        reservation.setStatut(StatutReservation.ACQUISE);
        reservation.setLignes(lignesReservation);
        return reservationRepository.save(reservation);
    }

    /** LIVRABLE V8.0 Sec.6 : compensation, idempotente (une reservation deja LIBEREE ne l'est pas deux fois). */
    @Transactional
    public void liberer(Long commandeId) {
        reservationRepository.findByCommandeId(commandeId).ifPresent(reservation -> {
            if (reservation.getStatut() == StatutReservation.LIBEREE) {
                return;
            }
            for (LigneReservation ligne : reservation.getLignes()) {
                Produit produit = produitRepository.findById(ligne.getProduitId())
                        .orElseThrow(() -> new RessourceIntrouvableException("Produit introuvable : " + ligne.getProduitId()));
                produit.setQteStock(produit.getQteStock() + ligne.getQuantite());
            }
            reservation.setStatut(StatutReservation.LIBEREE);
            reservationRepository.save(reservation);
        });
    }
}
