package com.ecom.catalogueservice.messaging;

import com.ecom.catalogueservice.service.CommandeSagaService;
import com.ecom.contratevent.client.CommandeClientValideeEvent;
import com.ecom.contratevent.commande.CommandeAnnuleeEvent;
import com.ecom.contratevent.commun.TopicsEvenements;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/** LIVRABLE V8.0 Sec.7 : les deux faits recus par catalogue-service. */
@Component
public class CommandeSagaListener {

    private final CommandeSagaService commandeSagaService;

    public CommandeSagaListener(CommandeSagaService commandeSagaService) {
        this.commandeSagaService = commandeSagaService;
    }

    @KafkaListener(topics = TopicsEvenements.COMMANDE_CLIENT_VALIDEE, groupId = "catalogue-service")
    public void surClientValidee(CommandeClientValideeEvent event) {
        commandeSagaService.traiterClientValidee(event);
    }

    @KafkaListener(topics = TopicsEvenements.COMMANDE_ANNULEE, groupId = "catalogue-service")
    public void surAnnulation(CommandeAnnuleeEvent event) {
        commandeSagaService.traiterAnnulation(event);
    }
}
