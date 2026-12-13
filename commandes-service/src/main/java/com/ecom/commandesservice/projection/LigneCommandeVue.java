package com.ecom.commandesservice.projection;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.math.BigDecimal;

/** Ligne de la vue, avec les champs d'affichage du produit. */
@Data
@NoArgsConstructor
@Entity
@Table(name = "ligne_commande_vue")
public class LigneCommandeVue {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "commande_id", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private CommandeVue commandeVue;

    @Column(nullable = false)
    private Long produitId;

    private String produitNom;

    private String produitDescription;

    private String produitsku;

    private int quantite;

    @Column(precision = 19, scale = 2)
    private BigDecimal prixUnitaire;

    @Column(precision = 19, scale = 2)
    private BigDecimal sousTotal;
}
