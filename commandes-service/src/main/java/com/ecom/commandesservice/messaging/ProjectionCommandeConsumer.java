package com.ecom.commandesservice.messaging;

import com.ecom.commandesservice.enums.StatutCommande;
import com.ecom.commandesservice.service.ProjectionCommandeService;
import com.ecom.contratevent.catalogue.CommandeProduitRefuseeEvent;
import com.ecom.contratevent.catalogue.CommandeProduitReserveeEvent;
import com.ecom.contratevent.client.CommandeClientRefuseeEvent;
import com.ecom.contratevent.client.CommandeClientValideeEvent;
import com.ecom.contratevent.commande.CommandeAnnuleeEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

/** Alimente la vue de lecture depuis les faits, dans son propre groupe et sa propre transaction. */
@Slf4j
@Component
@AllArgsConstructor
public class ProjectionCommandeConsumer {

    private static final String GROUPE = "commandes-service-projection-group";

    private final ObjectMapper objectMapper;
    private final ProjectionCommandeService projection;

    @KafkaListener(topics = "${app.kafka.topic.commande-client-validee}", groupId = GROUPE)
    public void surClientValide(@Payload String charge) {
        CommandeClientValideeEvent e = lire(charge, CommandeClientValideeEvent.class,
                "commande.client.validee");
        projection.projeter(e.commande(), StatutCommande.EN_ATTENTE_STOCK, null);
    }

    @KafkaListener(topics = "${app.kafka.topic.commande-client-refusee}", groupId = GROUPE)
    public void surClientRefuse(@Payload String charge) {
        CommandeClientRefuseeEvent e = lire(charge, CommandeClientRefuseeEvent.class,
                "commande.client.refusee");
        projection.projeter(e.commande(), StatutCommande.ANNULEE, e.motif());
    }

    @KafkaListener(topics = "${app.kafka.topic.commande-produit-reservee}", groupId = GROUPE)
    public void surProduitReserve(@Payload String charge) {
        CommandeProduitReserveeEvent e = lire(charge, CommandeProduitReserveeEvent.class,
                "commande.produit.reservee");
        projection.projeter(e.commande(), StatutCommande.CONFIRMEE, null);
    }

    @KafkaListener(topics = "${app.kafka.topic.commande-produit-refusee}", groupId = GROUPE)
    public void surProduitRefuse(@Payload String charge) {
        CommandeProduitRefuseeEvent e = lire(charge, CommandeProduitRefuseeEvent.class,
                "commande.produit.refusee");
        projection.projeter(e.commande(), StatutCommande.ANNULEE, e.motif());
    }

    @KafkaListener(topics = "${app.kafka.topic.commande-annulee}", groupId = GROUPE)
    public void surAnnulation(@Payload String charge) {
        CommandeAnnuleeEvent e = lire(charge, CommandeAnnuleeEvent.class, "commande.annulee");
        projection.projeter(e.commande(), StatutCommande.ANNULEE, e.motif());
    }

    private <T> T lire(String charge, Class<T> type, String topic) {
        try {
            return objectMapper.readValue(charge, type);
        } catch (Exception ex) {
            log.error("[Vue] Message illisible sur {} : {}", topic, ex.getMessage());
            throw new IllegalArgumentException("Événement illisible sur " + topic, ex);
        }
    }
}
