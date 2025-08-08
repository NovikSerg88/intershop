package com.novik.intershop.service;

import com.novik.intershop.dto.ItemDto;
import com.novik.intershop.utils.Action;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Map;

public interface CartService {
    Mono<Void> changeItemCountInCart(Long id, Action action);

    Flux<ItemDto> getCart();

    Mono<Map<Long, Integer>> getCartItemsWithCounts();

    Mono<Void> clearCart();
}
