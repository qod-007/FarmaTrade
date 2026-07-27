package com.farmatrade.billing.controller;

import com.farmatrade.billing.dto.CreateOrderResponse;
import com.farmatrade.billing.dto.PaymentConfirmationRequest;
import com.farmatrade.billing.service.RazorpayService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/payment")
@RequiredArgsConstructor
public class PaymentController {

    private final RazorpayService razorpayService;

    @PostMapping("/create-order")
    public CreateOrderResponse createOrder(@RequestParam Long invoiceId) {
        return razorpayService.createOrder(invoiceId);
    }

    @PostMapping("/verify")
    public String verifyPayment(@RequestBody PaymentConfirmationRequest request) {
        return razorpayService.verifyPayment(request);
    }
}
