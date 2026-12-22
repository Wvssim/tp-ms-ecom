package com.ecom.clientsservice.messaging;

import com.ecom.contratevent.client.CommandeClientRefuseeEvent;
import com.ecom.contratevent.client.CommandeClientValideeEvent;
import com.ecom.contratevent.commun.CommandePayload;
import com.ecom.contratevent.commun.EnvelopeEvenement;
import com.ecom.contratevent.commun.TopicsEvenements;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

/** LIVRABLE V8.0 Sec.7 : clients-service publie commande.client.validee / .refusee. */
@Service
public class CommandeEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(CommandeEventPublisher.class);

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public CommandeEventPublisher(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publierClientValidee(EnvelopeEvenement source, CommandePayload commande) {
        CommandeClientValideeEvent event = CommandeClientValideeEvent.depuis(source, commande);
        envoyer(TopicsEvenements.COMMANDE_CLIENT_VALIDEE, commande.id(), event);
    }

    public void publierClientRefusee(EnvelopeEvenement source, CommandePayload commande, String motif) {
        CommandeClientRefuseeEvent event = CommandeClientRefuseeEvent.depuis(source, commande, motif);
        envoyer(TopicsEvenements.COMMANDE_CLIENT_REFUSEE, commande.id(), event);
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
