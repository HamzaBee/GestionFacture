package com.app.invoicemanagement.livraison.mapper;

import com.app.invoicemanagement.livraison.dto.LivraisonResponseDTO;
import com.app.invoicemanagement.livraison.model.Livraison;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper
public interface LivraisonMapper {
    LivraisonMapper INSTANCE = Mappers.getMapper(LivraisonMapper.class);

    @Mapping(source = "invoice.id", target = "invoiceId")
    @Mapping(source = "invoice.invoiceNumber", target = "invoiceNumber")
    LivraisonResponseDTO toResponseDTO(Livraison livraison);
}
