package com.novik.intershop.service;

import com.novik.intershop.dto.ItemDto;
import com.novik.intershop.utils.Action;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;

public interface CartService {
    Mono<Void> changeItemCountInCart(Long id, Action action);

    List<ItemDto> getCart();

    Map<Long, Integer> getCartItemsWithCounts();

    void clearCart();
}
