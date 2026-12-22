package com.ecom.clientsservice.service;

import com.ecom.clientsservice.entite.Client;
import com.ecom.clientsservice.messaging.CommandeEventPublisher;
import com.ecom.clientsservice.repository.ClientRepository;
import com.ecom.contratevent.commande.CommandeCreeeEvent;
import com.ecom.contratevent.commun.CommandePayload;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * LIVRABLE V8.0 Sec.7 : clients-service applique sa regle de validation sur commande.cree
 * (etat accepte = 1, toute autre valeur refuse). Lecture seule : aucune ecriture, donc
 * rejouable sans garde particuliere en V8.0.
 */
@Service
public class CommandeSagaService {

    private static final Logger log = LoggerFactory.getLogger(CommandeSagaService.class);

    private final ClientRepository clientRepository;
    private final CommandeEventPublisher commandeEventPublisher;

    public CommandeSagaService(ClientRepository clientRepository, CommandeEventPublisher commandeEventPublisher) {
        this.clientRepository = clientRepository;
        this.commandeEventPublisher = commandeEventPublisher;
    }

    public void traiterCommandeCreee(CommandeCreeeEvent event) {
        CommandePayload commande = event.commande();
        Optional<Client> client = clientRepository.findById(commande.clientId());
        if (client.isEmpty()) {
            log.info("[Saga] Client introuvable pour commandeId={} clientId={}", commande.id(), commande.clientId());
            commandeEventPublisher.publierClientRefusee(event, commande, "client_introuvable");
            return;
        }
        if (client.get().getEtat() != 1) {
            commandeEventPublisher.publierClientRefusee(event, commande, "client_suspendu");
            return;
        }
        CommandePayload payloadEnrichi = commande.avecEmailClient(client.get().getEmail());
        commandeEventPublisher.publierClientValidee(event, payloadEnrichi);
    }
}
