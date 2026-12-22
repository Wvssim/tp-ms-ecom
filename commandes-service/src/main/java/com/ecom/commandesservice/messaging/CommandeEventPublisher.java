package com.ecom.commandesservice.messaging;

import com.ecom.commandesservice.entite.Commande;
import com.ecom.commandesservice.mapper.CommandeEventMapper;
import com.ecom.contratevent.commande.CommandeAnnuleeEvent;
import com.ecom.contratevent.commande.CommandeConfirmeeEvent;
import com.ecom.contratevent.commande.CommandeCreeeEvent;
import com.ecom.contratevent.commun.CommandePayload;
import com.ecom.contratevent.commun.EnvelopeEvenement;
import com.ecom.contratevent.commun.TopicsEvenements;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

/**
 * LIVRABLE V8.0 Sec.7 : commandes-service publie commande.cree, commande.confirmee et
 * commande.annulee. Sur commande.annulee recu en entree (Sec.6), ce producteur n'est pas
 * sollicite : aucune republication, pour ne pas auto-alimenter la chaine causale.
 */
@Service
@Slf4j
public class CommandeEventPublisher {

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final CommandeEventMapper commandeEventMapper;

    public CommandeEventPublisher(KafkaTemplate<String, Object> kafkaTemplate, CommandeEventMapper commandeEventMapper) {
        this.kafkaTemplate = kafkaTemplate;
        this.commandeEventMapper = commandeEventMapper;
    }

    /** Evenement racine : correlationId = idempotencyKey, pas de causationId. */
    public void publierCreation(Commande commande) {
        CommandePayload payload = commandeEventMapper.versPayload(commande);
        CommandeCreeeEvent event = CommandeCreeeEvent.nouveau(payload, commande.getIdempotencyKey());
        envoyer(TopicsEvenements.COMMANDE_CREE, commande.getId(), event);
    }

    public void publierConfirmee(EnvelopeEvenement source, Commande commande) {
        CommandePayload payload = commandeEventMapper.versPayload(commande);
        CommandeConfirmeeEvent event = CommandeConfirmeeEvent.depuis(source, payload);
        envoyer(TopicsEvenements.COMMANDE_CONFIRMEE, commande.getId(), event);
    }

    public void publierAnnulee(EnvelopeEvenement source, Commande commande, String motif) {
        CommandePayload payload = commandeEventMapper.versPayload(commande);
        CommandeAnnuleeEvent event = CommandeAnnuleeEvent.depuis(source, payload, motif);
        envoyer(TopicsEvenements.COMMANDE_ANNULEE, commande.getId(), event);
    }

    private void envoyer(String topic, Long commandeId, Object event) {
        // Cle Kafka = commandeId : une commande = une partition, donc un ordre (Sec.4.1).
        String cle = commandeId.toString();
        kafkaTemplate.send(topic, cle, event).whenComplete((result, ex) -> {
            if (ex != null) {
                // LIMITE V8.0 : si Kafka est indisponible apres le commit, l'evenement est
                // perdu. L'Outbox (V8.1) resoudra cette limite.
                log.error("[Kafka] Echec de publication sur {} pour commandeId={} : {}", topic, commandeId, ex.getMessage());
            } else {
                log.info("[Kafka] Evenement publie sur {} : commandeId={} partition={} offset={}",
                        topic, commandeId, result.getRecordMetadata().partition(), result.getRecordMetadata().offset());
            }
        });
    }
}
