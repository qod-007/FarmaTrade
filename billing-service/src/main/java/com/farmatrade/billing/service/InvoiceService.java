package com.farmatrade.billing.service;

import com.farmatrade.billing.dto.SaleCompletedRequest;
import com.farmatrade.billing.entity.Invoice;
import com.farmatrade.billing.repository.InvoiceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class InvoiceService {

    private final InvoiceRepository invoiceRepository;

    public Invoice createPendingInvoice(SaleCompletedRequest request) {

        Invoice invoice = Invoice.builder()
                .saleId(request.getSaleId())
                .buyerId(request.getBuyerId())
                .farmerId(request.getFarmerId())
                .amount(request.getAmount())
                .invoiceNumber("INV-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                .status("PENDING")
                .build();

        return invoiceRepository.save(invoice);
    }
}
