package com.ecom.commandesservice.service;

import com.ecom.commandesservice.entite.Commande;
import com.ecom.commandesservice.entite.LigneCommande;
import com.ecom.commandesservice.enums.StatutCommande;
import com.ecom.commandesservice.mapper.CommandeEventMapper;
import com.ecom.commandesservice.messaging.CommandeEventPublisher;
import com.ecom.commandesservice.repository.CommandeRepository;
import com.ecom.contratevent.commande.CommandeCreeeEvent;
import com.ecom.contratevent.commun.CommandePayload;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.Optional;

/** Crée la commande, son événement et la vue de lecture, dans une seule transaction. */
@Service
@AllArgsConstructor
public class CommandeService {

    private final CommandeRepository commandeRepository;
    private final CommandeEventMapper eventMapper;
    private final CommandeEventPublisher eventPublisher;
    private final ProjectionCommandeService projection;

    /** Enregistre la commande et son fait {@code commande.cree} dans la même transaction. */
    @Transactional
    public Commande createCommande(Commande commande, String idempotencyKey) {
        if (idempotencyKey == null || idempotencyKey.isBlank()
                || idempotencyKey.length() > 255) {
            throw new IllegalArgumentException("Clé d’idempotence invalide");
        }

        Optional<Commande> commandeExistante =
                commandeRepository.findCommandeByIdempotencyKey(idempotencyKey);
        if (commandeExistante.isPresent()) {
            throw new IllegalArgumentException("Opération déjà traitée");
        }
        commande.setIdempotencyKey(idempotencyKey);
        commande.setDateCommande(new Date());
        commande.setStatut(StatutCommande.EN_ATTENTE_CLIENT);

        for (LigneCommande ligne : commande.getLignesCommande()) {
            ligne.setCommande(commande);
        }

        Commande enregistree = commandeRepository.save(commande);

        CommandePayload payload = eventMapper.toPayload(enregistree);
        CommandeCreeeEvent evenement = CommandeCreeeEvent.creer(payload, idempotencyKey);
        eventPublisher.publier(evenement);

        // Vue et écriture partagent la transaction : les deux modèles restent cohérents.
        projection.projeter(payload, StatutCommande.EN_ATTENTE_CLIENT, null);

        return enregistree;
    }
}
