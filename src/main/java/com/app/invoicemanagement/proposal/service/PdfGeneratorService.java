package com.app.invoicemanagement.proposal.service;

import com.app.invoicemanagement.proposal.dto.ProposalItem;
import com.app.invoicemanagement.proposal.dto.ProposalRequest;
import com.app.invoicemanagement.proposal.dto.AttestationRequest;
import com.app.invoicemanagement.proposal.dto.ClientAttestationRequest;
import com.lowagie.text.*;
import com.lowagie.text.pdf.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;

@Slf4j
@Service
public class PdfGeneratorService {

    // ── Colors ──────────────────────────────────────
    private static final Color GREEN_DARK  = new Color(0, 100, 0);
    private static final Color GREEN_BG    = new Color(34, 139, 34);
    private static final Color WHITE       = Color.WHITE;
    private static final Color LIGHT_GRAY  = new Color(245, 245, 245);
    private static final Color BORDER_GRAY = new Color(180, 180, 180);

    // ── Fonts ───────────────────────────────────────
    private static final Font TITLE_FONT      = new Font(Font.HELVETICA, 13, Font.BOLD, GREEN_DARK);
    private static final Font NORMAL_FONT     = new Font(Font.HELVETICA, 9, Font.NORMAL);
    private static final Font BOLD_FONT       = new Font(Font.HELVETICA, 9, Font.BOLD);
    private static final Font SMALL_FONT      = new Font(Font.HELVETICA, 8, Font.NORMAL);
    private static final Font SMALL_BOLD      = new Font(Font.HELVETICA, 8, Font.BOLD);
    private static final Font HEADER_FONT     = new Font(Font.HELVETICA, 9, Font.BOLD, WHITE);
    private static final Font GREEN_SMALL     = new Font(Font.HELVETICA, 8, Font.NORMAL, GREEN_DARK);
    private static final Font FOOTER_FONT     = new Font(Font.HELVETICA, 7, Font.NORMAL);
    private static final Font FOOTER_BOLD     = new Font(Font.HELVETICA, 8, Font.BOLD);
    private static final Font WHITE_BOLD      = new Font(Font.HELVETICA, 9, Font.BOLD, WHITE);
    private static final Font BIG_GREEN_BOLD  = new Font(Font.HELVETICA, 11, Font.BOLD, GREEN_DARK);

    private static final BigDecimal TVA_RATE = new BigDecimal("0.20");

    // ═══════════════════════════════════════════════
    // PUBLIC API
    // ═══════════════════════════════════════════════

    public byte[] generateProposal(ProposalRequest req) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        Document doc = new Document(PageSize.A4, 30, 30, 20, 30);

        try {
            PdfWriter.getInstance(doc, baos);
            doc.open();

            addHeader(doc, req);
            doc.add(spacer(10));
            addClientBox(doc, req);
            doc.add(spacer(10));
            addServiceTable(doc, req);
            doc.add(spacer(6));
            addTotalsSection(doc, req);
            doc.add(spacer(20));
            addSignatureSection(doc);
            doc.add(spacer(20));
            addCompanyFooter(doc);

            doc.close();
        } catch (Exception e) {
            log.error("PDF generation failed", e);
            throw new RuntimeException("Failed to generate PDF", e);
        }

        return baos.toByteArray();
    }

    public byte[] generateInvoiceAttestation(AttestationRequest req) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        Document doc = new Document(PageSize.A4, 30, 30, 20, 30);

        try {
            PdfWriter.getInstance(doc, baos);
            doc.open();

            addSimpleHeader(doc);
            
            // Decorative line
            doc.add(spacer(5));
            PdfPTable line = new PdfPTable(1);
            line.setWidthPercentage(100);
            PdfPCell cell = new PdfPCell();
            cell.setBorder(Rectangle.BOTTOM);
            cell.setBorderWidth(1f);
            cell.setBorderColor(GREEN_DARK);
            line.addCell(cell);
            doc.add(line);

            doc.add(spacer(15));

            Paragraph title = new Paragraph("ATTESTATION DE FACTURATION", TITLE_FONT);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(10);
            doc.add(title);
            doc.add(spacer(10));

            Paragraph body = new Paragraph();
            body.setLeading(16f);
            body.setAlignment(Element.ALIGN_JUSTIFIED);
            body.add(new Chunk("Je soussignée, la Direction de la société ", NORMAL_FONT));
            body.add(new Chunk("HOME SHIELD", BOLD_FONT));
            body.add(new Chunk(", atteste par la présente que la facture n° ", NORMAL_FONT));
            body.add(new Chunk(safe(req.getInvoiceNumber()), BOLD_FONT));
            body.add(new Chunk(", établie au bénéfice de :\n\n", NORMAL_FONT));
            doc.add(body);

            Paragraph clientName = new Paragraph(safe(req.getRaisonSociale()).toUpperCase(), new Font(Font.HELVETICA, 12, Font.BOLD, Color.BLACK));
            clientName.setAlignment(Element.ALIGN_CENTER);
            clientName.setSpacingBefore(5);
            clientName.setSpacingAfter(10);
            doc.add(clientName);

            Paragraph details = new Paragraph();
            details.setLeading(16f);
            details.add(new Chunk("Est validée pour un montant total de ", NORMAL_FONT));
            details.add(new Chunk(formatMoney(req.getAmount() != null ? req.getAmount() : BigDecimal.ZERO), BOLD_FONT));
            details.add(new Chunk(", relative à la prestation de service catégorie ", NORMAL_FONT));
            details.add(new Chunk(safe(req.getCategory()), BOLD_FONT));
            details.add(new Chunk(", en date du ", NORMAL_FONT));
            details.add(new Chunk(safe(req.getPaymentDate()), BOLD_FONT));
            details.add(new Chunk(".\n\nLa présente attestation est délivrée à l'intéressé(e) pour servir et valoir ce que de droit.", NORMAL_FONT));
            doc.add(details);

            doc.add(spacer(20));
            Paragraph place = new Paragraph("Fait à Casablanca, le " + safe(req.getTodayDate()), NORMAL_FONT);
            place.setAlignment(Element.ALIGN_RIGHT);
            doc.add(place);

            doc.add(spacer(15));
            addSignatureSection(doc);
            
            doc.add(spacer(15));
            addCompanyFooter(doc);

            doc.close();
        } catch (Exception e) {
            log.error("Attestation generation failed", e);
            throw new RuntimeException("Failed to generate Attestation", e);
        }
        return baos.toByteArray();
    }

    public byte[] generateClientAttestation(ClientAttestationRequest req) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        Document doc = new Document(PageSize.A4, 30, 30, 20, 30);

        try {
            PdfWriter.getInstance(doc, baos);
            doc.open();

            addSimpleHeader(doc);

            // Decorative line
            doc.add(spacer(5));
            PdfPTable line = new PdfPTable(1);
            line.setWidthPercentage(100);
            PdfPCell cell = new PdfPCell();
            cell.setBorder(Rectangle.BOTTOM);
            cell.setBorderWidth(1f);
            cell.setBorderColor(GREEN_DARK);
            line.addCell(cell);
            doc.add(line);

            doc.add(spacer(15));

            Paragraph title = new Paragraph("ATTESTATION DE SITUATION CLIENT", TITLE_FONT);
            title.setAlignment(Element.ALIGN_CENTER);
            doc.add(title);
            doc.add(spacer(15));

            Paragraph body = new Paragraph();
            body.setLeading(16f);
            body.setAlignment(Element.ALIGN_JUSTIFIED);
            body.add(new Chunk("Je soussignée, la Direction de la société ", NORMAL_FONT));
            body.add(new Chunk("HOME SHIELD", BOLD_FONT));
            body.add(new Chunk(", atteste par la présente que la société désignée ci-après :\n\n", NORMAL_FONT));
            doc.add(body);

            Paragraph clientName = new Paragraph(safe(req.getRaisonSociale()).toUpperCase(), new Font(Font.HELVETICA, 12, Font.BOLD, Color.BLACK));
            clientName.setAlignment(Element.ALIGN_CENTER);
            clientName.setSpacingAfter(10);
            doc.add(clientName);

            Paragraph infoText = new Paragraph("Est enregistrée dans nos registres en tant que partenaire commercial actif. Cette attestation confirme les informations d'identification suivantes :", NORMAL_FONT);
            infoText.setSpacingAfter(10);
            doc.add(infoText);

            PdfPTable infoTable = new PdfPTable(2);
            infoTable.setWidthPercentage(80);
            infoTable.setHorizontalAlignment(Element.ALIGN_CENTER);
            infoTable.setWidths(new float[]{30, 70});

            addInfoRow(infoTable, "Contact :", safe(req.getContactPerson()));
            addInfoRow(infoTable, "Adresse :", safe(req.getAddress()));
            addInfoRow(infoTable, "Email :", safe(req.getEmail()));
            doc.add(infoTable);

            doc.add(spacer(15));
            doc.add(new Paragraph("La présente attestation est délivrée pour servir et valoir ce que de droit.", NORMAL_FONT));

            doc.add(spacer(15));
            Paragraph place = new Paragraph("Fait à Casablanca, le " + safe(req.getTodayDate()), NORMAL_FONT);
            place.setAlignment(Element.ALIGN_RIGHT);
            doc.add(place);

            doc.add(spacer(15));
            addSignatureSection(doc);
            doc.add(spacer(15));
            addCompanyFooter(doc);

            doc.close();
        } catch (Exception e) {
            log.error("Client Attestation generation failed", e);
            throw new RuntimeException("Failed to generate Client Attestation", e);
        }
        return baos.toByteArray();
    }

    public byte[] generateBonLivraison(com.app.invoicemanagement.proposal.dto.LivraisonPdfRequest req) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        Document doc = new Document(PageSize.A4, 30, 30, 20, 30);

        try {
            PdfWriter.getInstance(doc, baos);
            doc.open();

            addSimpleHeader(doc);

            // Decorative line
            doc.add(spacer(5));
            PdfPTable line = new PdfPTable(1);
            line.setWidthPercentage(100);
            PdfPCell cell = new PdfPCell();
            cell.setBorder(Rectangle.BOTTOM);
            cell.setBorderWidth(1f);
            cell.setBorderColor(GREEN_DARK);
            line.addCell(cell);
            doc.add(line);

            doc.add(spacer(15));

            Paragraph title = new Paragraph("BON DE LIVRAISON", TITLE_FONT);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(10);
            doc.add(title);
            doc.add(spacer(10));

            // BL Info table
            PdfPTable infoTable = new PdfPTable(2);
            infoTable.setWidthPercentage(80);
            infoTable.setHorizontalAlignment(Element.ALIGN_CENTER);
            infoTable.setWidths(new float[]{35, 65});

            addInfoRow(infoTable, "N° Bon de Livraison :", safe(req.getBonLivraisonNumber()));
            addInfoRow(infoTable, "N° Facture associée :", safe(req.getInvoiceNumber()));
            addInfoRow(infoTable, "Client :", safe(req.getClientName()));
            addInfoRow(infoTable, "Date d'émission :", safe(req.getDateEmission()));
            addInfoRow(infoTable, "Date de livraison :", safe(req.getDateLivraison(), "Non livrée"));
            addInfoRow(infoTable, "Statut :", safe(req.getStatus()));
            doc.add(infoTable);

            doc.add(spacer(20));

            Paragraph body = new Paragraph();
            body.setLeading(16f);
            body.setAlignment(Element.ALIGN_JUSTIFIED);
            body.add(new Chunk("Je soussignée, la Direction de la société ", NORMAL_FONT));
            body.add(new Chunk("HOME SHIELD", BOLD_FONT));
            body.add(new Chunk(", atteste par la présente que le bon de livraison n° ", NORMAL_FONT));
            body.add(new Chunk(safe(req.getBonLivraisonNumber()), BOLD_FONT));
            body.add(new Chunk(", associé à la facture n° ", NORMAL_FONT));
            body.add(new Chunk(safe(req.getInvoiceNumber()), BOLD_FONT));
            body.add(new Chunk(", a été établi au bénéfice de :\n\n", NORMAL_FONT));
            doc.add(body);

            Paragraph clientName = new Paragraph(safe(req.getClientName()).toUpperCase(), new Font(Font.HELVETICA, 12, Font.BOLD, Color.BLACK));
            clientName.setAlignment(Element.ALIGN_CENTER);
            clientName.setSpacingBefore(5);
            clientName.setSpacingAfter(10);
            doc.add(clientName);

            Paragraph details = new Paragraph();
            details.setLeading(16f);
            String statusText = "LIVREE".equalsIgnoreCase(safe(req.getStatus()))
                    ? "Les marchandises/services ont été livrés en date du " + safe(req.getDateLivraison(), "—") + "."
                    : "Les marchandises/services sont en attente de livraison.";
            details.add(new Chunk(statusText, NORMAL_FONT));
            details.add(new Chunk("\n\nLa présente attestation est délivrée à l'intéressé(e) pour servir et valoir ce que de droit.", NORMAL_FONT));
            doc.add(details);

            doc.add(spacer(20));
            Paragraph place = new Paragraph("Fait à Casablanca, le " + safe(req.getTodayDate()), NORMAL_FONT);
            place.setAlignment(Element.ALIGN_RIGHT);
            doc.add(place);

            doc.add(spacer(15));
            addSignatureSection(doc);

            doc.add(spacer(15));
            addCompanyFooter(doc);

            doc.close();
        } catch (Exception e) {
            log.error("Bon de Livraison generation failed", e);
            throw new RuntimeException("Failed to generate Bon de Livraison", e);
        }
        return baos.toByteArray();
    }

    private void addInfoRow(PdfPTable table, String label, String value) {
        PdfPCell c1 = new PdfPCell(new Phrase(label, BOLD_FONT));
        c1.setBorder(Rectangle.NO_BORDER);
        c1.setPadding(5);
        table.addCell(c1);

        PdfPCell c2 = new PdfPCell(new Phrase(value, NORMAL_FONT));
        c2.setBorder(Rectangle.NO_BORDER);
        c2.setPadding(5);
        table.addCell(c2);
    }

    private void addSimpleHeader(Document doc) throws DocumentException {
        PdfPTable header = new PdfPTable(2);
        header.setWidthPercentage(100);
        header.setWidths(new float[]{50, 50});

        PdfPCell logoCell = new PdfPCell();
        logoCell.setBorder(Rectangle.NO_BORDER);
        try {
            ClassPathResource res = new ClassPathResource("static/images/logo.png");
            Image logo = Image.getInstance(res.getURL());
            logo.scaleToFit(100, 100);
            logoCell.addElement(logo);
        } catch (Exception e) {
            logoCell.addElement(new Paragraph("HOME SHIELD", BIG_GREEN_BOLD));
        }

        PdfPCell infoCell = new PdfPCell();
        infoCell.setBorder(Rectangle.NO_BORDER);
        infoCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        Paragraph info = new Paragraph("HOME SHIELD S.A.R.L\nCasablanca, Maroc\nContact@homeshield.ma", SMALL_FONT);
        info.setAlignment(Element.ALIGN_RIGHT);
        infoCell.addElement(info);

        header.addCell(logoCell);
        header.addCell(infoCell);
        doc.add(header);
    }

    // ═══════════════════════════════════════════════
    // SECTION BUILDERS
    // ═══════════════════════════════════════════════

    /** Top header: Logo left, proposal info right */
    private void addHeader(Document doc, ProposalRequest req) throws DocumentException {
        PdfPTable header = new PdfPTable(2);
        header.setWidthPercentage(100);
        header.setWidths(new float[]{35, 65});

        // ── Left: Logo ──
        PdfPCell logoCell = new PdfPCell();
        logoCell.setBorder(Rectangle.NO_BORDER);
        logoCell.setVerticalAlignment(Element.ALIGN_MIDDLE);

        try {
            ClassPathResource res = new ClassPathResource("static/images/logo.png");
            Image logo = Image.getInstance(res.getURL());
            logo.scaleToFit(110, 110);
            logoCell.addElement(logo);
        } catch (Exception e) {
            log.warn("Logo not found at static/images/logo.png — using text fallback");
            Paragraph fallback = new Paragraph("HOME SHIELD", BIG_GREEN_BOLD);
            fallback.add(new Chunk("\nPEST & RODENT CONTROL", GREEN_SMALL));
            logoCell.addElement(fallback);
        }

        // ── Right: Proposal metadata ──
        PdfPCell infoCell = new PdfPCell();
        infoCell.setBorder(Rectangle.NO_BORDER);
        infoCell.setHorizontalAlignment(Element.ALIGN_RIGHT);

        Paragraph title = new Paragraph("Proposition " + safe(req.getProposalNumber()), TITLE_FONT);
        title.setAlignment(Element.ALIGN_RIGHT);
        infoCell.addElement(title);

        Paragraph dateLine = new Paragraph();
        dateLine.setAlignment(Element.ALIGN_RIGHT);
        dateLine.add(new Chunk("Date de proposition : ", SMALL_FONT));
        dateLine.add(new Chunk(safe(req.getProposalDate()), SMALL_BOLD));
        infoCell.addElement(dateLine);

        Paragraph validLine = new Paragraph();
        validLine.setAlignment(Element.ALIGN_RIGHT);
        validLine.add(new Chunk("Date de fin de validité : ", SMALL_FONT));
        validLine.add(new Chunk(safe(req.getValidityDate()), SMALL_BOLD));
        infoCell.addElement(validLine);

        Paragraph codeLine = new Paragraph();
        codeLine.setAlignment(Element.ALIGN_RIGHT);
        codeLine.add(new Chunk("Code client : ", SMALL_FONT));
        codeLine.add(new Chunk(safe(req.getClientCode()), SMALL_BOLD));
        infoCell.addElement(codeLine);

        header.addCell(logoCell);
        header.addCell(infoCell);
        doc.add(header);
    }

    /** Client info box (DOVIS + Client Name + Address) */
    private void addClientBox(Document doc, ProposalRequest req) throws DocumentException {
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{40, 60});

        PdfPCell left = new PdfPCell();
        left.setBorder(Rectangle.BOX);
        left.setBorderColor(BORDER_GRAY);
        left.setPadding(8);
        left.addElement(new Paragraph("DOVIS : N° " + safe(req.getDovisNumber()), BOLD_FONT));

        PdfPCell right = new PdfPCell();
        right.setBorder(Rectangle.BOX);
        right.setBorderColor(BORDER_GRAY);
        right.setPadding(8);
        right.setHorizontalAlignment(Element.ALIGN_CENTER);

        Paragraph clientName = new Paragraph(safe(req.getClientName()), BOLD_FONT);
        clientName.setAlignment(Element.ALIGN_CENTER);
        right.addElement(clientName);

        Paragraph clientAddr = new Paragraph(safe(req.getClientAddress()), NORMAL_FONT);
        clientAddr.setAlignment(Element.ALIGN_CENTER);
        right.addElement(clientAddr);

        table.addCell(left);
        table.addCell(right);
        doc.add(table);
    }

    /** Main service description table with pricing */
    private void addServiceTable(Document doc, ProposalRequest req) throws DocumentException {
        PdfPTable table = new PdfPTable(5);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{40, 12, 12, 10, 14});

        // ── Table Headers ──
        String[] headers = {"Désignation", "Qté", "P.U.HT", "TVA", "Total HT"};
        for (String h : headers) {
            PdfPCell cell = new PdfPCell(new Phrase(h, HEADER_FONT));
            cell.setBackgroundColor(GREEN_BG);
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            cell.setPadding(6);
            cell.setBorderColor(BORDER_GRAY);
            table.addCell(cell);
        }

        // ── "Prestations de Services" section header ──
        PdfPCell sectionCell = fullWidthCell("Prestations de Services", BOLD_FONT, 5);
        sectionCell.setPaddingTop(8);
        sectionCell.setPaddingBottom(6);
        sectionCell.setBackgroundColor(LIGHT_GRAY);
        table.addCell(sectionCell);

        // ── Service Items ──
        if (req.getItems() != null) {
            for (ProposalItem item : req.getItems()) {
                // Description row spanning designation column
                if (item.getDesignation() != null && !item.getDesignation().isBlank()) {
                    // If this item has pricing, show description + pricing on same logical block
                    PdfPCell descCell = new PdfPCell();
                    descCell.setBorderColor(BORDER_GRAY);
                    descCell.setPadding(5);

                    Paragraph desc = new Paragraph(item.getDesignation(), NORMAL_FONT);
                    descCell.addElement(desc);

                    // Add details below designation if present
                    if (item.getDetails() != null && !item.getDetails().isBlank()) {
                        Paragraph details = new Paragraph(item.getDetails(), SMALL_FONT);
                        details.setSpacingBefore(3);
                        descCell.addElement(details);
                    }

                    table.addCell(descCell);

                    // Pricing columns
                    if (item.getQuantity() != null && item.getUnitPrice() != null) {
                        String qtyDisplay = item.getQuantity() + " " + safe(item.getQuantityUnit());
                        BigDecimal totalHT = item.getUnitPrice()
                                .multiply(BigDecimal.valueOf(item.getQuantity()));

                        table.addCell(centerCell(qtyDisplay, BOLD_FONT));
                        table.addCell(centerCell(formatMoney(item.getUnitPrice()), NORMAL_FONT));
                        table.addCell(centerCell("20%", NORMAL_FONT));
                        table.addCell(centerCell(formatMoney(totalHT), BOLD_FONT));
                    } else {
                        // No pricing — fill with empty cells
                        for (int i = 0; i < 4; i++) {
                            table.addCell(emptyCell());
                        }
                    }
                }
            }
        }

        // ── Additional Notes (Frequency, preventive schedule, product info) ──
        if (req.getAdditionalNotes() != null && !req.getAdditionalNotes().isBlank()) {
            PdfPCell notesCell = fullWidthCell(null, null, 5);
            notesCell.setPadding(8);
            notesCell.setBackgroundColor(LIGHT_GRAY);

            // Split by newlines and render
            String[] lines = req.getAdditionalNotes().split("\\n");
            for (String line : lines) {
                String trimmed = line.trim();
                if (trimmed.isEmpty()) continue;
                Font f = trimmed.startsWith("(") ? new Font(Font.HELVETICA, 8, Font.ITALIC, GREEN_DARK)
                        : (trimmed.toUpperCase().equals(trimmed) ? SMALL_BOLD : SMALL_FONT);
                Paragraph p = new Paragraph(trimmed, f);
                p.setSpacingAfter(2);
                notesCell.addElement(p);
            }

            table.addCell(notesCell);
        }

        doc.add(table);
    }

    /** Totals section — outside the main table */
    private void addTotalsSection(Document doc, ProposalRequest req) throws DocumentException {
        // Calculate totals
        BigDecimal totalHT = BigDecimal.ZERO;
        if (req.getItems() != null) {
            for (ProposalItem item : req.getItems()) {
                if (item.getQuantity() != null && item.getUnitPrice() != null) {
                    totalHT = totalHT.add(
                            item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity()))
                    );
                }
            }
        }
        BigDecimal totalTVA = totalHT.multiply(TVA_RATE).setScale(2, RoundingMode.HALF_UP);
        BigDecimal totalTTC = totalHT.add(totalTVA);

        PdfPTable totals = new PdfPTable(3);
        totals.setWidthPercentage(100);
        totals.setWidths(new float[]{50, 20, 18});

        // Row 1: Payment method | Total | amount
        String payMethod = "Règlement TTC par " + safe(req.getPaymentMethod(), "chèque au virement ou bien en espèce");
        totals.addCell(leftCell(payMethod, SMALL_FONT));
        totals.addCell(greenLabelCell("Total"));
        totals.addCell(amountCell(formatMoney(totalHT)));

        // Row 2: Payment timing | Total TVA 20% | amount
        String payTiming = "Règlement par " + safe(req.getPaymentTiming(), "à la fin de chaque passage");
        totals.addCell(leftCell(payTiming, SMALL_FONT));

        PdfPCell tvaLabel = new PdfPCell(new Phrase("Total TVA 20%", WHITE_BOLD));
        tvaLabel.setBackgroundColor(GREEN_BG);
        tvaLabel.setHorizontalAlignment(Element.ALIGN_CENTER);
        tvaLabel.setPadding(5);
        tvaLabel.setBorderColor(BORDER_GRAY);
        totals.addCell(tvaLabel);
        totals.addCell(amountCell(formatMoney(totalTVA)));

        // Row 3: Order to | Total | TTC amount
        totals.addCell(leftCell("À l'ordre de HOME SHIELD", SMALL_FONT));
        totals.addCell(greenLabelCell("Total"));
        PdfPCell ttcCell = amountCell(formatMoney(totalTTC));
        ttcCell.setBackgroundColor(new Color(255, 255, 200));
        totals.addCell(ttcCell);

        doc.add(totals);
    }

    /** Signature block */
    private void addSignatureSection(Document doc) throws DocumentException {
        Paragraph sigText = new Paragraph(
                "Cachet, Date, Signature et mention \"Bon pour Accord\"",
                new Font(Font.HELVETICA, 9, Font.ITALIC, Color.DARK_GRAY)
        );
        sigText.setAlignment(Element.ALIGN_CENTER);
        doc.add(sigText);
        doc.add(spacer(6));

        // Empty signature box
        PdfPTable sigBox = new PdfPTable(1);
        sigBox.setWidthPercentage(60);
        PdfPCell box = new PdfPCell(new Phrase(" \n \n \n \n ", NORMAL_FONT));
        box.setMinimumHeight(80);
        box.setBorderColor(BORDER_GRAY);
        box.setBorderWidth(1.5f);
        sigBox.addCell(box);
        doc.add(sigBox);
    }

    /** Company legal footer */
    private void addCompanyFooter(Document doc) throws DocumentException {
        Paragraph sep = new Paragraph(" ");
        sep.setSpacingAfter(8);
        doc.add(sep);

        Paragraph name = new Paragraph("HOME SHIELD SARLAU", FOOTER_BOLD);
        name.setAlignment(Element.ALIGN_CENTER);
        doc.add(name);

        Paragraph addr = new Paragraph(
                "IMMEUBLE SEMERAMIS ANGLE RUE MOHAMED KAMAL ET RUE MOHAMED FAKIR N 27 ETG 9 CASABLANCA",
                FOOTER_FONT
        );
        addr.setAlignment(Element.ALIGN_CENTER);
        doc.add(addr);

        Paragraph contact = new Paragraph(
                "+212660258377  homeshield-ma@outlook.com",
                FOOTER_FONT
        );
        contact.setAlignment(Element.ALIGN_CENTER);
        doc.add(contact);

        Paragraph legal = new Paragraph(
                "I.F:71800925 _ R.C: 713827 (Tribunal de Casablanca) _ C.N.S.S : 35100946 _ ICE : 003895413000076",
                FOOTER_FONT
        );
        legal.setAlignment(Element.ALIGN_CENTER);
        doc.add(legal);
    }

    // ═══════════════════════════════════════════════
    // UTILITY HELPERS
    // ═══════════════════════════════════════════════

    private PdfPCell centerCell(String text, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        cell.setPadding(5);
        cell.setBorderColor(BORDER_GRAY);
        return cell;
    }

    private PdfPCell leftCell(String text, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setHorizontalAlignment(Element.ALIGN_LEFT);
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        cell.setPadding(5);
        cell.setBorderColor(BORDER_GRAY);
        return cell;
    }

    private PdfPCell emptyCell() {
        PdfPCell cell = new PdfPCell(new Phrase(""));
        cell.setBorderColor(BORDER_GRAY);
        cell.setPadding(5);
        return cell;
    }

    private PdfPCell fullWidthCell(String text, Font font, int colspan) {
        PdfPCell cell;
        if (text != null) {
            cell = new PdfPCell(new Phrase(text, font));
        } else {
            cell = new PdfPCell();
        }
        cell.setColspan(colspan);
        cell.setPadding(5);
        cell.setBorderColor(BORDER_GRAY);
        return cell;
    }

    private PdfPCell greenLabelCell(String text) {
        PdfPCell cell = new PdfPCell(new Phrase(text, WHITE_BOLD));
        cell.setBackgroundColor(GREEN_BG);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setPadding(5);
        cell.setBorderColor(BORDER_GRAY);
        return cell;
    }

    private PdfPCell amountCell(String text) {
        PdfPCell cell = new PdfPCell(new Phrase(text, BOLD_FONT));
        cell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        cell.setPadding(5);
        cell.setBorderColor(BORDER_GRAY);
        return cell;
    }

    private Paragraph spacer(float height) {
        Paragraph p = new Paragraph(" ");
        p.setSpacingAfter(height);
        return p;
    }

    private String formatMoney(BigDecimal val) {
        return val.setScale(2, RoundingMode.HALF_UP).toString() + " MAD";
    }

    private String safe(String val) {
        return val != null ? val : "";
    }

    private String safe(String val, String defaultVal) {
        return (val != null && !val.isBlank()) ? val : defaultVal;
    }
}
