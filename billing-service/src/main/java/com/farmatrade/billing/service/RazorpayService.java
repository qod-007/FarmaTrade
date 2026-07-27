package com.farmatrade.billing.service;

import com.farmatrade.billing.dto.CreateOrderResponse;
import com.farmatrade.billing.dto.PaymentConfirmationRequest;
import com.farmatrade.billing.entity.Invoice;
import com.farmatrade.billing.repository.InvoiceRepository;
import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import com.razorpay.Utils;
import lombok.RequiredArgsConstructor;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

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
            logger.error("Unable to initialize Razorpay Client", e);
            throw new RuntimeException("Unable to initialize Razorpay Client", e);
        }
    }

    public CreateOrderResponse createOrder(Long invoiceId) {

        logger.info("Creating Razorpay order for Invoice ID: {}", invoiceId);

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

            logger.info("Razorpay order created successfully. Order ID: " + order.get("id"));

            return CreateOrderResponse.builder()
                    .orderId(order.get("id"))
                    .amount(invoice.getAmount())
                    .currency(order.get("currency"))
                    .keyId(keyId)
                    .build();

        } catch (Exception e) {
            logger.error("Failed to create Razorpay order for Invoice ID: {}", invoiceId, e);
            throw new RuntimeException("Failed to create Razorpay Order", e);
        }
    }

    public String verifyPayment(PaymentConfirmationRequest request) {

        logger.info("Verifying payment for Order ID: {}", request.getRazorpayOrderId());

        try {

            JSONObject payload = new JSONObject();

            payload.put("razorpay_order_id", request.getRazorpayOrderId());
            payload.put("razorpay_payment_id", request.getRazorpayPaymentId());
            payload.put("razorpay_signature", request.getRazorpaySignature());

            boolean verified = Utils.verifyPaymentSignature(payload, keySecret);

            if (!verified) {
                logger.warn("Invalid payment signature for Order ID: {}", request.getRazorpayOrderId());
                throw new RuntimeException("Invalid payment signature");
            }

            Invoice invoice = invoiceRepository.findByRazorpayOrderId(request.getRazorpayOrderId())
                    .orElseThrow(() -> new RuntimeException("Invoice not found"));

            invoice.setStatus("PAID");
            invoice.setRazorpayPaymentId(request.getRazorpayPaymentId());
            invoice.setPaidAt(LocalDateTime.now());

            invoiceRepository.save(invoice);

            logger.info("Payment verified successfully for Invoice ID: {}", invoice.getInvoiceId());

            return "Payment verified successfully";

        } catch (Exception e) {
            logger.error("Payment verification failed", e);
            throw new RuntimeException("Payment verification failed", e);
        }
    }
}
