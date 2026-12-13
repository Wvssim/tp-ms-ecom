package com.ecom.commandesservice.projection;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

/** Accès au modèle de lecture. */
public interface CommandeVueRepository extends JpaRepository<CommandeVue, Long> {

    /** Verrouille la ligne de vue pour sérialiser deux projections de la même commande. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select v from CommandeVue v where v.commandeId = :id")
    Optional<CommandeVue> verrouiller(@Param("id") Long id);
}
