package com.novik.intershop.service;

import com.novik.intershop.client.PayClient;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private final PayClient payClient;

    @Override
    public Mono<BigDecimal> checkBalance() {
        return payClient.getBalance();
    }

    @Override
    public Mono<Boolean> pay(BigDecimal amount) {
        return payClient.pay(amount);
    }
}
