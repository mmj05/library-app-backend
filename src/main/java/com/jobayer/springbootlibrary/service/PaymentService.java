package com.jobayer.springbootlibrary.service;

import com.jobayer.springbootlibrary.dao.PaymentRepository;
import com.jobayer.springbootlibrary.entity.Payment;
import com.jobayer.springbootlibrary.exception.NotFoundException;
import com.jobayer.springbootlibrary.requestmodels.PaymentInfoRequest;
import com.jobayer.springbootlibrary.responsemodels.FeesResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Map;

/**
 * NOTE: payments are MOCKED. createPaymentIntent returns a fake client secret and
 * markPaid clears fees without verifying any charge. Before calling this a Stripe
 * integration, use Stripe test mode and confirm the PaymentIntent server-side
 * (or via webhook) before clearing the balance.
 */
@Service
@Transactional
public class PaymentService {

    private final PaymentRepository paymentRepository;

    public PaymentService(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    @Transactional(readOnly = true)
    public FeesResponse feesFor(String userEmail) {
        Payment payment = paymentRepository.findByUserEmail(userEmail);
        return new FeesResponse(payment == null ? BigDecimal.ZERO : payment.getAmount());
    }

    public Map<String, String> createPaymentIntent(PaymentInfoRequest request, String userEmail) {
        findPayment(userEmail);
        long timestamp = System.currentTimeMillis();
        String clientSecret = "pi_mock" + timestamp + "_secret_mock" + timestamp;
        return Map.of("client_secret", clientSecret);
    }

    public void markPaid(String userEmail) {
        Payment payment = findPayment(userEmail);
        payment.setAmount(BigDecimal.ZERO);
        paymentRepository.save(payment);
    }

    private Payment findPayment(String userEmail) {
        Payment payment = paymentRepository.findByUserEmail(userEmail);
        if (payment == null) {
            throw new NotFoundException("No payment account for this user.");
        }
        return payment;
    }
}
