package com.ecom.commandesservice.service;

import com.ecom.commandesservice.dto.CommandeDto;
import com.ecom.commandesservice.dto.CommandeDtoDetail;
import com.ecom.commandesservice.dto.CommandeDtoFull;
import com.ecom.commandesservice.exception.RessourceIntrouvableException;
import com.ecom.commandesservice.mapper.CommandeVueMapper;
import com.ecom.commandesservice.projection.CommandeVueRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Lectures servies uniquement par la vue de lecture. */
@Service
@AllArgsConstructor
public class CommandeLectureService {

    private final CommandeVueRepository commandeVueRepository;
    private final CommandeVueMapper mapper;

    @Transactional(readOnly = true)
    public List<CommandeDto> listall() {
        return commandeVueRepository.findAll().stream().map(mapper::toDto).toList();
    }

    @Transactional(readOnly = true)
    public CommandeDtoDetail getById(Long id) {
        return commandeVueRepository.findById(id)
                .map(mapper::toDetail)
                .orElseThrow(() -> new RessourceIntrouvableException("Commande introuvable"));
    }

    @Transactional(readOnly = true)
    public CommandeDtoFull getFullById(Long id) {
        return commandeVueRepository.findById(id)
                .map(mapper::toFull)
                .orElseThrow(() -> new RessourceIntrouvableException("Commande introuvable"));
    }
}
