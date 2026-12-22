package com.ecom.commandesservice.service;

import com.ecom.commandesservice.dto.CommandeDtoFull;
import com.ecom.commandesservice.dto.LigneCommandeDtoFull;
import com.ecom.commandesservice.entite.Commande;
import com.ecom.commandesservice.enums.StatutCommande;
import com.ecom.commandesservice.exception.RessourceIntrouvableException;
import com.ecom.commandesservice.feignClient.ClientDto;
import com.ecom.commandesservice.feignClient.ProduitDto;
import com.ecom.commandesservice.feignClient.ResilientRequests;
import com.ecom.commandesservice.mapper.CommandeMapperDetailFull;
import com.ecom.commandesservice.messaging.CommandeEventPublisher;
import com.ecom.commandesservice.repository.CommandeRepository;
import com.ecom.commandesservice.util.TransactionUtils;
import io.github.resilience4j.ratelimiter.RequestNotPermitted;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Service
public class CommandeService {
    private final CommandeRepository commandeRepository;
    private final ResilientRequests resilientRequests;
    private final CommandeMapperDetailFull commandeMapperDetailFull;
    private final CommandeEventPublisher commandeEventPublisher;

    public CommandeService(CommandeRepository commandeRepository,
                           ResilientRequests resilientRequests,
                           CommandeMapperDetailFull commandeMapperDetailFull,
                           CommandeEventPublisher commandeEventPublisher) {
        this.commandeRepository = commandeRepository;
        this.resilientRequests = resilientRequests;
        this.commandeMapperDetailFull = commandeMapperDetailFull;
        this.commandeEventPublisher = commandeEventPublisher;
    }

    public List<Commande> listallCommande() {
        return commandeRepository.findAll();
    }

    public Commande getCommandeById(Long id) {
        return commandeRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Commande introuvable"));
    }

    // GET reste synchrone (Sec.1) : lecture tolerante via Feign, avec repli cache/vide.
    @RateLimiter(name = "consultation", fallbackMethod = "ConsultationLimitee")
    @Transactional(readOnly = true)
    public CommandeDtoFull getCommandeFullById(Long id) {
        Commande commande = commandeRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Commande introuvable"));
        CommandeDtoFull commandeDtoFull = commandeMapperDetailFull.toDto(commande);

        ClientDto client = resilientRequests.getClientByIdFb(commande.getClientId());
        commandeDtoFull.setClientEmail(client.getEmail());
        commandeDtoFull.setClientName(client.getName());
        for (LigneCommandeDtoFull ligne : commandeDtoFull.getLignesCommande()) {
            ProduitDto produit = resilientRequests.getProduitByIdFb(ligne.getProduitId());
            ligne.setProduitsku(produit.getSku());
            ligne.setProduitNom(produit.getNom());
            ligne.setProduitDescription(produit.getDescription());
        }
        return commandeDtoFull;
    }
    public CommandeDtoFull ConsultationLimitee(Long id, RequestNotPermitted cause) {
          Commande commande=this.getCommandeById(id);
         return commandeMapperDetailFull.toDto(commande);
    }

    /**
     * LIVRABLE V8.0 Sec.4.4/Sec.8.5 : la commande est enregistree immediatement, sans
     * appeler les autres services (ni lecture, ni ecriture). Les quantites sont connues,
     * les prix et l'e-mail du client ne le sont pas encore : ils seront remplis au fil
     * du flux par clients-service puis catalogue-service.
     */
    @Transactional
    public Commande createCommande(Commande commande, String idempotencyKey) {
        if (idempotencyKey == null || idempotencyKey.isBlank()
                || idempotencyKey.length() > 255) {
            throw new IllegalArgumentException("Clé d’idempotence invalide");
        }

        Optional<Commande> commandeExistante = commandeRepository.findCommandeByIdempotencyKey(idempotencyKey);
        if (commandeExistante.isPresent()) {
            throw new IllegalArgumentException("Opération déjà traitée");
        }
        commande.setIdempotencyKey(idempotencyKey);
        commande.setDateCommande(new Date());
        commande.setStatut(StatutCommande.EN_ATTENTE_CLIENT);
        Commande savedCommande = commandeRepository.save(commande);

        // LIVRABLE V8.0 Sec.8.7 : publication apres le commit, jamais dans la transaction.
        TransactionUtils.afterCommit(() -> commandeEventPublisher.publierCreation(savedCommande));

        return savedCommande;
    }
}
