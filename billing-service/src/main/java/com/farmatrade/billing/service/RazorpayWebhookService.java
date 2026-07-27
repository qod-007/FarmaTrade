package com.farmatrade.billing.service;

import com.farmatrade.billing.dto.RazorpayWebhookPayload;
import com.farmatrade.billing.entity.Invoice;
import com.farmatrade.billing.entity.InvoiceStatus;
import com.farmatrade.billing.repository.InvoiceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class RazorpayWebhookService {

    private final InvoiceRepository invoiceRepository;
    private final PayoutLedgerService payoutLedgerService;

    public void processWebhook(String signature, RazorpayWebhookPayload payload) {

        if (payload == null
                || payload.getPayload() == null
                || payload.getPayload().getPayment() == null
                || payload.getPayload().getPayment().getEntity() == null) {
            return;
        }

        String orderId = payload.getPayload().getPayment().getEntity().getOrder_id();
        String paymentId = payload.getPayload().getPayment().getEntity().getId();

        Invoice invoice = invoiceRepository
                .findByRazorpayOrderId(orderId)
                .orElseThrow(() -> new RuntimeException("Invoice not found"));

        invoice.setStatus(InvoiceStatus.PAID);
        invoice.setRazorpayPaymentId(paymentId);
        invoice.setPaidAt(LocalDateTime.now());

        invoiceRepository.save(invoice);

        payoutLedgerService.createLedgerEntry(invoice);
    }
}
