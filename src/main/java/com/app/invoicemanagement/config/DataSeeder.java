package com.app.invoicemanagement.config;

import com.app.invoicemanagement.invoice.model.Invoice;
import com.app.invoicemanagement.invoice.model.enums.InvoiceCategory;
import com.app.invoicemanagement.invoice.model.enums.PaymentMethod;
import com.app.invoicemanagement.invoice.model.enums.PaymentStatus;
import com.app.invoicemanagement.invoice.repository.InvoiceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final InvoiceRepository invoiceRepository;

    private static final String[] RAISON_SOCIALES = {
        "Maison El Baraka", "Coffee Shop Oran", "Atelier Mécanique Bensalem",
        "Magasin Centrale", "Boulangerie El Hana", "Superette Nour",
        "Restaurant Le Palmier", "Hôtel Atlas", "Librairie Ibn Sina",
        "Pharmacie El Afia", "Clinique El Hayat", "Imprimerie Moderne",
        "Garage Auto Center", "Épicerie Fatima", "Salon Coiffure Élégance",
        "Quincaillerie Hassan", "Menuiserie Fraternité", "École Lumière",
        "Électroménager Top", "Mode Femme Luxe", "Marché du Peuple",
        "Bijouterie El Wiam", "Fleuriste Paradis", "Cybercafé NetPro",
        "Pâtisserie Orientale", "Droguerie El Amal", "Transports Sahara",
        "Cantine Sociale Tlemcen", "Coopérative Agraire Nord", "Laverie Express"
    };

    private static final String[] CONTACTS = {
        "0551-234-567", "0661-890-123", "0771-456-789",
        "0550-111-222", "0660-333-444", "0770-555-666",
        "0552-777-888", "0662-999-000", "0772-123-456",
        "0553-654-321", "0663-987-654", "0773-246-802"
    };

    private static final InvoiceCategory[]  CATEGORIES    = InvoiceCategory.values();
    private static final PaymentMethod[]    METHODS       = PaymentMethod.values();
    private static final PaymentStatus[]    STATUSES      = PaymentStatus.values();

    @Override
    public void run(String... args) {
        if (invoiceRepository.count() > 0) {
            log.info("Database already seeded — skipping.");
            return;
        }

        Random rnd = new Random(42);
        List<Invoice> invoices = new ArrayList<>(100);
        LocalDate base = LocalDate.of(2025, 1, 1);

        for (int i = 1; i <= 100; i++) {
            String rs = RAISON_SOCIALES[rnd.nextInt(RAISON_SOCIALES.length)];
            InvoiceCategory cat  = CATEGORIES[rnd.nextInt(CATEGORIES.length)];
            PaymentMethod   meth = METHODS[rnd.nextInt(METHODS.length)];
            PaymentStatus   stat = STATUSES[rnd.nextInt(STATUSES.length)];
            String contact = CONTACTS[rnd.nextInt(CONTACTS.length)];

            // Spread dates across 2025–2026
            LocalDate date = base.plusDays(rnd.nextInt(470));

            // Random amount 500 – 98 000
            double raw = 500 + rnd.nextDouble() * 97_500;
            BigDecimal amount = BigDecimal.valueOf(raw).setScale(2, RoundingMode.HALF_UP);

            String invoiceNum  = String.valueOf(i);
            String deliveryNum = String.valueOf(i);

            invoices.add(Invoice.builder()
                    .category(cat)
                    .raisonSociale(rs)
                    .invoiceNumber(invoiceNum)
                    .deliveryNoteNumber(deliveryNum)
                    .amount(amount)
                    .paymentDate(date)
                    .paymentMethod(meth)
                    .paymentStatus(stat)
                    .contact(contact)
                    .build());
        }

        invoiceRepository.saveAll(invoices);
        log.info("✅ DataSeeder: 100 fake invoices inserted successfully.");
    }
}
