package com.ecom.catalogueservice.entite;

import jakarta.persistence.Embeddable;

/** Quantite reservee pour un produit : necessaire pour recrediter exactement a la liberation (Sec.6). */
@Embeddable
public class LigneReservation {

    private Long produitId;
    private int quantite;

    public LigneReservation() {
    }

    public LigneReservation(Long produitId, int quantite) {
        this.produitId = produitId;
        this.quantite = quantite;
    }

    public Long getProduitId() {
        return produitId;
    }

    public void setProduitId(Long produitId) {
        this.produitId = produitId;
    }

    public int getQuantite() {
        return quantite;
    }

    public void setQuantite(int quantite) {
        this.quantite = quantite;
    }
}
