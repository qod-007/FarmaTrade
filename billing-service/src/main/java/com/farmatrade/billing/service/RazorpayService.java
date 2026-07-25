package com.farmatrade.billing.service;

import com.razorpay.RazorpayClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class RazorpayService {

    private final RazorpayClient razorpayClient;

    public RazorpayService(
            @Value("${razorpay.key-id}") String keyId,
            @Value("${razorpay.key-secret}") String keySecret) throws Exception {

        this.razorpayClient = new RazorpayClient(keyId, keySecret);
    }

    public RazorpayClient getClient() {
        return razorpayClient;
    }
}
