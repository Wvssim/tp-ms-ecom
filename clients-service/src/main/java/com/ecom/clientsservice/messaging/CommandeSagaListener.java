package com.ecom.clientsservice.messaging;

import com.ecom.clientsservice.service.CommandeSagaService;
import com.ecom.contratevent.commande.CommandeCreeeEvent;
import com.ecom.contratevent.commun.TopicsEvenements;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/** LIVRABLE V8.0 Sec.7 : le fait recu par clients-service. */
@Component
public class CommandeSagaListener {

    private final CommandeSagaService commandeSagaService;

    public CommandeSagaListener(CommandeSagaService commandeSagaService) {
        this.commandeSagaService = commandeSagaService;
    }

    @KafkaListener(topics = TopicsEvenements.COMMANDE_CREE, groupId = "clients-service")
    public void surCommandeCreee(CommandeCreeeEvent event) {
        commandeSagaService.traiterCommandeCreee(event);
    }
}
