package com.ecom.commandesservice.mapper;

import com.ecom.commandesservice.dto.CommandeDto;
import com.ecom.commandesservice.dto.CommandeDtoDetail;
import com.ecom.commandesservice.dto.CommandeDtoFull;
import com.ecom.commandesservice.dto.LigneCommandeDto;
import com.ecom.commandesservice.dto.LigneCommandeDtoFull;
import com.ecom.commandesservice.projection.CommandeVue;
import com.ecom.commandesservice.projection.LigneCommandeVue;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/** Conversion de la vue de lecture vers les DTO de l'API. */
@Mapper(componentModel = "spring")
public interface CommandeVueMapper {

    @Mapping(target = "id", source = "commandeId")
    CommandeDto toDto(CommandeVue vue);

    @Mapping(target = "id", source = "commandeId")
    CommandeDtoDetail toDetail(CommandeVue vue);

    @Mapping(target = "id", source = "commandeId")
    CommandeDtoFull toFull(CommandeVue vue);

    LigneCommandeDto toLigneDto(LigneCommandeVue ligne);

    LigneCommandeDtoFull toLigneDtoFull(LigneCommandeVue ligne);
}
