package com.ecom.catalogueservice.entite;

import com.ecom.catalogueservice.enums.StatutReservation;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

/**
 * LIVRABLE V8.0 Sec.7 : la reservation acquise par le debit de stock (Sec.1, "au choix de
 * l'equipe pourvu que debit + verification + insertion soient dans une seule transaction").
 * La contrainte d'unicite sur commandeId est la garde d'idempotence qui empeche une double
 * reservation (sans elle, un rejeu double le debit).
 */
@Entity
@Table(name = "reservation")
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(unique = true, nullable = false)
    private Long commandeId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutReservation statut;

    @ElementCollection
    @CollectionTable(name = "reservation_ligne", joinColumns = @JoinColumn(name = "reservation_id"))
    private List<LigneReservation> lignes = new ArrayList<>();

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getCommandeId() {
        return commandeId;
    }

    public void setCommandeId(Long commandeId) {
        this.commandeId = commandeId;
    }

    public StatutReservation getStatut() {
        return statut;
    }

    public void setStatut(StatutReservation statut) {
        this.statut = statut;
    }

    public List<LigneReservation> getLignes() {
        return lignes;
    }

    public void setLignes(List<LigneReservation> lignes) {
        this.lignes = lignes;
    }
}
