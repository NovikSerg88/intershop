package com.novik.intershop.service;

import reactor.core.publisher.Mono;

import java.math.BigDecimal;

public interface PaymentService {

    Mono<BigDecimal> checkBalance();

    Mono<Boolean> pay(BigDecimal amount);
}
