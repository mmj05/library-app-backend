package com.jobayer.springbootlibrary.controller;

import java.util.Map;
import com.jobayer.springbootlibrary.entity.User;
import com.jobayer.springbootlibrary.requestmodels.PaymentInfoRequest;
import com.jobayer.springbootlibrary.responsemodels.FeesResponse;
import com.jobayer.springbootlibrary.service.PaymentService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payment/secure")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    /** The caller's outstanding fees. Replaces the public /api/payments/search/findByUserEmail. */
    @GetMapping("/fees")
    public FeesResponse myFees(@AuthenticationPrincipal User user) {
        return paymentService.feesFor(user.getEmail());
    }

    @PostMapping("/payment-intent")
    public Map<String, String> createPaymentIntent(@AuthenticationPrincipal User user,
                                                      @RequestBody PaymentInfoRequest paymentInfoRequest) {
        return paymentService.createPaymentIntent(paymentInfoRequest, user.getEmail());
    }

    @PutMapping("/payment-complete")
    public void paymentComplete(@AuthenticationPrincipal User user) {
        paymentService.markPaid(user.getEmail());
    }
}
