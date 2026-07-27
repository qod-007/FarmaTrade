package com.farmatrade.billing.controller;

import com.farmatrade.billing.dto.CreateOrderResponse;
import com.farmatrade.billing.dto.PaymentConfirmationRequest;
import com.farmatrade.billing.service.RazorpayService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/payment")
@RequiredArgsConstructor
public class PaymentController {

    private final RazorpayService razorpayService;

    @PostMapping("/create-order")
    public ResponseEntity<CreateOrderResponse> createOrder(
            @RequestParam Long invoiceId) {

        return ResponseEntity.ok(
                razorpayService.createOrder(invoiceId)
        );
    }

    @PostMapping("/verify")
    public ResponseEntity<String> verifyPayment(
            @Valid @RequestBody PaymentConfirmationRequest request) {

        return ResponseEntity.ok(
                razorpayService.verifyPayment(request)
        );
    }
}
