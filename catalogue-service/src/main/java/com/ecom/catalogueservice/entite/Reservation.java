package com.ecom.catalogueservice.entite;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/** Réservation du stock d'une commande ; commande_id est unique. */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "reservation",
        uniqueConstraints = @UniqueConstraint(columnNames = "commande_id"))
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "commande_id", nullable = false)
    private Long commandeId;

    @Column(name = "date_reservation", nullable = false)
    private Date dateReservation;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutReservation statut = StatutReservation.ACQUISE;
}
