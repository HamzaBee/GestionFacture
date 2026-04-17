package com.app.invoicemanagement.invoice.mapper;

import com.app.invoicemanagement.invoice.dto.InvoiceRequestDTO;
import com.app.invoicemanagement.invoice.dto.InvoiceResponseDTO;
import com.app.invoicemanagement.invoice.model.Invoice;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper
public interface InvoiceMapper {
    InvoiceMapper INSTANCE = Mappers.getMapper(InvoiceMapper.class);

    InvoiceResponseDTO toResponseDTO(Invoice invoice);
    
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "invoiceNumber", ignore = true)
    @Mapping(target = "deliveryNoteNumber", ignore = true)
    Invoice toEntity(InvoiceRequestDTO requestDTO);
}
