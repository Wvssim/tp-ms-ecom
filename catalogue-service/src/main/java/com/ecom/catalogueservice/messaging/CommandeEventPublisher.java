package com.ecom.catalogueservice.messaging;

import com.ecom.contratevent.catalogue.CommandeProduitRefuseeEvent;
import com.ecom.contratevent.catalogue.CommandeProduitReserveeEvent;
import com.ecom.contratevent.commun.CommandePayload;
import com.ecom.contratevent.commun.EnvelopeEvenement;
import com.ecom.contratevent.commun.TopicsEvenements;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

/** LIVRABLE V8.0 Sec.7 : catalogue-service publie commande.produit.reservee / .refusee. */
@Service
@Slf4j
public class CommandeEventPublisher {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public CommandeEventPublisher(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publierProduitReservee(EnvelopeEvenement source, CommandePayload commande, Long reservationId) {
        CommandeProduitReserveeEvent event = CommandeProduitReserveeEvent.depuis(source, commande, reservationId);
        envoyer(TopicsEvenements.COMMANDE_PRODUIT_RESERVEE, commande.id(), event);
    }

    public void publierProduitRefusee(EnvelopeEvenement source, CommandePayload commande, String motif) {
        CommandeProduitRefuseeEvent event = CommandeProduitRefuseeEvent.depuis(source, commande, motif);
        envoyer(TopicsEvenements.COMMANDE_PRODUIT_REFUSEE, commande.id(), event);
    }

    private void envoyer(String topic, Long commandeId, Object event) {
        String cle = commandeId.toString();
        kafkaTemplate.send(topic, cle, event).whenComplete((result, ex) -> {
            if (ex != null) {
                log.error("[Kafka] Echec de publication sur {} pour commandeId={} : {}", topic, commandeId, ex.getMessage());
            } else {
                log.info("[Kafka] Evenement publie sur {} : commandeId={} partition={} offset={}",
                        topic, commandeId, result.getRecordMetadata().partition(), result.getRecordMetadata().offset());
            }
        });
    }
}
