package com.farmatrade.billing.controller;

import com.farmatrade.billing.entity.Invoice;
import com.farmatrade.billing.service.InvoiceService;
import com.farmatrade.billing.service.PdfInvoiceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/invoice")
@RequiredArgsConstructor
public class InvoiceController {

    private final InvoiceService invoiceService;
    private final PdfInvoiceService pdfInvoiceService;

    @GetMapping("/{invoiceId}")
    public Invoice getInvoice(@PathVariable Long invoiceId) {
        return invoiceService.getInvoice(invoiceId);
    }

    @GetMapping("/buyer/{buyerId}")
    public List<Invoice> getBuyerInvoices(@PathVariable Long buyerId) {
        return invoiceService.getBuyerInvoices(buyerId);
    }

    @GetMapping("/farmer/{farmerId}")
    public List<Invoice> getFarmerInvoices(@PathVariable Long farmerId) {
        return invoiceService.getFarmerInvoices(farmerId);
    }

    @GetMapping("/{invoiceId}/pdf")
    public ResponseEntity<byte[]> downloadInvoice(@PathVariable Long invoiceId) {

        byte[] pdf = pdfInvoiceService.generateInvoicePdf(invoiceId);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(
                ContentDisposition.attachment()
                        .filename("invoice-" + invoiceId + ".pdf")
                        .build()
        );

        return ResponseEntity.ok()
                .headers(headers)
                .body(pdf);
    }
}
