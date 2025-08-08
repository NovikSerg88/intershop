package com.novik.intershop.service;

import com.novik.intershop.dto.OrderDto;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface OrderService {

    Flux<OrderDto> findOrders();

    Mono<OrderDto> findOrderById(Long id);

    Mono<Long> createOrderFromCart();
}
