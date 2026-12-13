package com.ecom.commandesservice.projection;

import com.ecom.commandesservice.enums.StatutCommande;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/** Vue de lecture dénormalisée d'une commande, alimentée par la saga. */
@Data
@NoArgsConstructor
@Entity
@Table(name = "commande_vue")
public class CommandeVue {

    /** Identifiant de la commande d'écriture. */
    @Id
    @Column(name = "commande_id", nullable = false)
    private Long commandeId;

    @Column(nullable = false)
    private Long clientId;

    private String idempotencyKey;

    private String clientName;

    private String clientEmail;

    private Date dateCommande;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutCommande statut;

    private String motifAnnulation;

    @Column(precision = 19, scale = 2)
    private BigDecimal prixTotal;

    @OneToMany(mappedBy = "commandeVue", cascade = CascadeType.ALL, orphanRemoval = true)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<LigneCommandeVue> lignesCommande = new ArrayList<>();
}
