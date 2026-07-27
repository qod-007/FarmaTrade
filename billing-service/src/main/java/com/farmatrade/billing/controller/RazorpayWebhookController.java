package com.farmatrade.billing.controller;

import com.farmatrade.billing.dto.RazorpayWebhookPayload;
import com.farmatrade.billing.service.RazorpayWebhookService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/webhook")
@RequiredArgsConstructor
public class RazorpayWebhookController {

    private final RazorpayWebhookService webhookService;

    @PostMapping("/razorpay")
    public ResponseEntity<String> receiveWebhook(
            @RequestHeader(value = "X-Razorpay-Signature", required = false)
            String signature,

            @RequestBody RazorpayWebhookPayload payload) {

        webhookService.processWebhook(signature, payload);

        return ResponseEntity.ok("Webhook processed");
    }
}
