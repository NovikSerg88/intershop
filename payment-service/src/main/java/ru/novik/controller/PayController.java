package ru.novik.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;
import ru.novik.service.PayService;

import java.math.BigDecimal;


@RestController
@RequestMapping("/api/v1/pay")
@RequiredArgsConstructor
public class PayController {

    private final PayService payService;

    @GetMapping("/balance")
    public Mono<BigDecimal> getBalance() {
        return payService.getBalance();
    }

    @PostMapping
    public Mono<Boolean> pay(@RequestParam BigDecimal amount) {
        return payService.pay(amount);
    }
}
