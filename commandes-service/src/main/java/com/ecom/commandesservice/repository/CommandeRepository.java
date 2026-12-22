package com.ecom.commandesservice.repository;

import com.ecom.commandesservice.entite.Commande;
import com.ecom.commandesservice.enums.StatutCommande;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.Optional;

@Repository
public interface CommandeRepository extends JpaRepository<Commande, Long> {
    Commande findCommandeById(Long numCommande);
    Optional<Commande> findCommandeByIdempotencyKey(String idempotencyKey);

    /**
     * LIVRABLE V8.0 Sec.5 : la condition d'etat est dans la requete, jamais dans un if en
     * memoire. Le nombre de lignes modifiees (0 ou 1) est l'arbitre de la concurrence et
     * du rejeu : 0 ligne = rejeu ou message tardif, on ne publie rien, on journalise.
     */
    @Modifying
    @Query("UPDATE Commande c SET c.statut = :nouveauStatut WHERE c.id = :id AND c.statut IN :statutsAttendus")
    int miseAJourStatutSiAttendu(@Param("id") Long id,
                                 @Param("nouveauStatut") StatutCommande nouveauStatut,
                                 @Param("statutsAttendus") Collection<StatutCommande> statutsAttendus);
}
