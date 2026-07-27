package com.farmatrade.billing.service;

import com.farmatrade.billing.dto.CreateOrderResponse;
import com.farmatrade.billing.entity.Invoice;
import com.farmatrade.billing.repository.InvoiceRepository;
import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import lombok.RequiredArgsConstructor;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RazorpayService {

    private static final Logger logger = LoggerFactory.getLogger(RazorpayService.class);

    private final InvoiceRepository invoiceRepository;

    @Value("${razorpay.key-id}")
    private String keyId;

    @Value("${razorpay.key-secret}")
    private String keySecret;

    private RazorpayClient getClient() {
        try {
            return new RazorpayClient(keyId, keySecret);
        } catch (RazorpayException e) {
            throw new RuntimeException(e);
        }
    }

    public CreateOrderResponse createOrder(Long invoiceId) {

        Invoice invoice = invoiceRepository.findById(invoiceId)
                .orElseThrow(() -> new RuntimeException("Invoice not found"));

        try {

            JSONObject request = new JSONObject();

            request.put("amount", Math.round(invoice.getAmount() * 100));
            request.put("currency", "INR");
            request.put("receipt", invoice.getInvoiceNumber());

            Order order = getClient().orders.create(request);

            invoice.setRazorpayOrderId(order.get("id"));
            invoiceRepository.save(invoice);

            return CreateOrderResponse.builder()
                    .orderId(order.get("id"))
                    .amount(invoice.getAmount())
                    .currency(order.get("currency"))
                    .keyId(keyId)
                    .build();

        } catch (Exception e) {
            throw new RuntimeException("Failed to create Razorpay Order", e);
        }
    }
}
