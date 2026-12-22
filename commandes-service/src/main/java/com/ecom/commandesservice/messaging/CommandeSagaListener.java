package com.ecom.commandesservice.messaging;

import com.ecom.commandesservice.service.CommandeSagaService;
import com.ecom.contratevent.catalogue.CommandeProduitRefuseeEvent;
import com.ecom.contratevent.catalogue.CommandeProduitReserveeEvent;
import com.ecom.contratevent.client.CommandeClientRefuseeEvent;
import com.ecom.contratevent.client.CommandeClientValideeEvent;
import com.ecom.contratevent.commande.CommandeAnnuleeEvent;
import com.ecom.contratevent.commun.TopicsEvenements;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/** LIVRABLE V8.0 Sec.7 : les cinq faits recus par commandes-service. */
@Component
public class CommandeSagaListener {

    private final CommandeSagaService commandeSagaService;

    public CommandeSagaListener(CommandeSagaService commandeSagaService) {
        this.commandeSagaService = commandeSagaService;
    }

    @KafkaListener(topics = TopicsEvenements.COMMANDE_CLIENT_VALIDEE, groupId = "commandes-service")
    public void surClientValidee(CommandeClientValideeEvent event) {
        commandeSagaService.traiterClientValidee(event);
    }

    @KafkaListener(topics = TopicsEvenements.COMMANDE_CLIENT_REFUSEE, groupId = "commandes-service")
    public void surClientRefusee(CommandeClientRefuseeEvent event) {
        commandeSagaService.traiterClientRefusee(event);
    }

    @KafkaListener(topics = TopicsEvenements.COMMANDE_PRODUIT_RESERVEE, groupId = "commandes-service")
    public void surProduitReservee(CommandeProduitReserveeEvent event) {
        commandeSagaService.traiterProduitReservee(event);
    }

    @KafkaListener(topics = TopicsEvenements.COMMANDE_PRODUIT_REFUSEE, groupId = "commandes-service")
    public void surProduitRefusee(CommandeProduitRefuseeEvent event) {
        commandeSagaService.traiterProduitRefusee(event);
    }

    @KafkaListener(topics = TopicsEvenements.COMMANDE_ANNULEE, groupId = "commandes-service")
    public void surAnnulation(CommandeAnnuleeEvent event) {
        commandeSagaService.traiterAnnulation(event);
    }
}
