package com.farmatrade.billing.service;

import com.farmatrade.billing.entity.Invoice;
import com.lowagie.text.Document;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfWriter;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;

@Service
@RequiredArgsConstructor
public class PdfInvoiceService {

    private static final Logger logger =
            LoggerFactory.getLogger(PdfInvoiceService.class);

    private final InvoiceService invoiceService;

    public byte[] generateInvoicePdf(Long invoiceId) {

        logger.info("Generating PDF for Invoice ID: {}", invoiceId);

        Invoice invoice = invoiceService.getInvoice(invoiceId);

        try {

            ByteArrayOutputStream out = new ByteArrayOutputStream();

            Document document = new Document();

            PdfWriter.getInstance(document, out);

            document.open();

            Font titleFont =
                    FontFactory.getFont(FontFactory.HELVETICA_BOLD, 20);

            document.add(new Paragraph("FarmaTrade Invoice", titleFont));
            document.add(new Paragraph(" "));
            document.add(new Paragraph("Invoice Number : " + invoice.getInvoiceNumber()));
            document.add(new Paragraph("Invoice ID     : " + invoice.getInvoiceId()));
            document.add(new Paragraph("Sale ID        : " + invoice.getSaleId()));
            document.add(new Paragraph("Buyer ID       : " + invoice.getBuyerId()));
            document.add(new Paragraph("Farmer ID      : " + invoice.getFarmerId()));
            document.add(new Paragraph("Crop           : " + invoice.getCropName()));
            document.add(new Paragraph(" "));
            // Previously only "Amount" (the base winning price) was shown, with no breakdown --
            // a buyer looking at the PDF had no way to see how the total was actually made up.
            document.add(new Paragraph("Winning price  : ₹ " + invoice.getAmount()));
            document.add(new Paragraph("Platform fee   : ₹ " + invoice.getPlatformFee()));
            document.add(new Paragraph("GST            : ₹ " + invoice.getGst()));
            document.add(new Paragraph("Grand total    : ₹ " + invoice.getTotalAmount()));
            document.add(new Paragraph(" "));
            document.add(new Paragraph("Status         : " + invoice.getStatus()));
            document.add(new Paragraph("Order ID       : " + invoice.getRazorpayOrderId()));
            document.add(new Paragraph("Payment ID     : " + invoice.getRazorpayPaymentId()));
            document.add(new Paragraph("Created At     : " + invoice.getCreatedAt()));
            document.add(new Paragraph("Paid At        : " + invoice.getPaidAt()));

            document.close();

            logger.info("PDF generated successfully for Invoice ID: {}", invoiceId);

            return out.toByteArray();

        } catch (Exception e) {

            logger.error("Failed to generate PDF for Invoice ID: {}", invoiceId, e);

            throw new RuntimeException("Unable to generate PDF", e);
        }
    }
}
