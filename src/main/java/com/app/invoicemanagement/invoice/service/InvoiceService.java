package com.app.invoicemanagement.invoice.service;

import com.app.invoicemanagement.invoice.dto.InvoiceSearchCriteria;
import com.app.invoicemanagement.invoice.mapper.InvoiceMapper;
import com.app.invoicemanagement.invoice.model.Invoice;
import com.app.invoicemanagement.invoice.dto.InvoiceRequestDTO;
import com.app.invoicemanagement.invoice.dto.InvoiceResponseDTO;
import com.app.invoicemanagement.invoice.repository.InvoiceRepository;
import com.app.invoicemanagement.invoice.repository.InvoiceSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class InvoiceService {

    private final InvoiceRepository invoiceRepository;

    public Page<InvoiceResponseDTO> searchInvoices(InvoiceSearchCriteria criteria, Pageable pageable) {
        Specification<Invoice> spec = InvoiceSpecification.buildSpecification(criteria);
        return invoiceRepository.findAll(spec, pageable).map(InvoiceMapper.INSTANCE::toResponseDTO);
    }

    public List<InvoiceResponseDTO> getAllInvoices() {
        return invoiceRepository.findAll().stream()
                .map(InvoiceMapper.INSTANCE::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public InvoiceResponseDTO createInvoice(InvoiceRequestDTO requestDTO) {
        Invoice invoice = InvoiceMapper.INSTANCE.toEntity(requestDTO);
        Invoice savedInvoice = invoiceRepository.save(invoice);
        // Auto-generate invoice number and delivery note number based on the assigned ID
        String generatedNumber = String.valueOf(savedInvoice.getId());
        savedInvoice.setInvoiceNumber(generatedNumber);
        savedInvoice.setDeliveryNoteNumber(generatedNumber);
        
        savedInvoice = invoiceRepository.save(savedInvoice);
        
        return InvoiceMapper.INSTANCE.toResponseDTO(savedInvoice);
    }

    public void deleteInvoice(Long id) {
        invoiceRepository.deleteById(id);
    }
}
