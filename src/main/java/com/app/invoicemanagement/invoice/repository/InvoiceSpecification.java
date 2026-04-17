package com.app.invoicemanagement.invoice.repository;

import com.app.invoicemanagement.invoice.dto.InvoiceSearchCriteria;
import com.app.invoicemanagement.invoice.model.Invoice;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public class InvoiceSpecification {

    public static Specification<Invoice> buildSpecification(InvoiceSearchCriteria criteria) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (criteria.getId() != null) {
                predicates.add(cb.equal(root.get("id"), criteria.getId()));
            }

            if (criteria.getRaisonSociale() != null && !criteria.getRaisonSociale().isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("raisonSociale")), "%" + criteria.getRaisonSociale().toLowerCase() + "%"));
            }

            if (criteria.getStartDate() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("paymentDate"), criteria.getStartDate()));
            }

            if (criteria.getEndDate() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("paymentDate"), criteria.getEndDate()));
            }

            if (criteria.getCategory() != null) {
                predicates.add(cb.equal(root.get("category"), criteria.getCategory()));
            }

            if (criteria.getPaymentStatus() != null) {
                predicates.add(cb.equal(root.get("paymentStatus"), criteria.getPaymentStatus()));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
