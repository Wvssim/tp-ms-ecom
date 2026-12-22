package com.ecom.notificationservice.messaging;

import com.ecom.contratevent.commande.CommandeConfirmeeEvent;
import com.ecom.contratevent.commun.TopicsEvenements;
import com.ecom.notificationservice.dto.NotificationEmailDto;
import com.ecom.notificationservice.service.NotificationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * LIVRABLE V8.0 Sec.7 : notification-service reagit a un fait terminal (commande.confirmee),
 * ne decide rien, envoie l'e-mail a emailClient.
 */
@Component
@Slf4j
public class CommandeConfirmeeListener {

    private final NotificationService notificationService;

    public CommandeConfirmeeListener(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @KafkaListener(topics = TopicsEvenements.COMMANDE_CONFIRMEE, groupId = "notification-service-group")
    public void surCommandeConfirmee(CommandeConfirmeeEvent event) {
        var commande = event.commande();
        NotificationEmailDto dto = new NotificationEmailDto(
                commande.emailClient(),
                "Commande n° " + commande.id() + " confirmée",
                "Bonjour, votre commande n° " + commande.id()
                        + " est confirmée. Montant : " + commande.prixTotal() + "."
        );
        notificationService.envoyerEmail(dto);
        log.info("[Kafka] Email de confirmation envoye : eventId={} commandeId={} destinataire={}",
                event.eventId(), commande.id(), commande.emailClient());
    }
}
