package com.novik.intershop.service;

import com.novik.intershop.dto.ItemDto;
import com.novik.intershop.utils.Action;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.Map;

import static java.util.Objects.isNull;

@Service
@RequiredArgsConstructor
@Slf4j
public class CartServiceImpl implements CartService {

    private final ItemService itemService;
    private final SecurityService securityService;

    private final Map<Long, Map<Long, Integer>> cart = new HashMap<>();

    @Override
    public Mono<Void> changeItemCountInCart(Long id, Action action) {
        log.info("Изменение корзины: id={}, action={}", id, action);
        return securityService.getCurrentUserId().flatMap(
                userId -> {
                    Map<Long, Integer> userCart = cart.computeIfAbsent(userId, k -> new HashMap<>());

                    switch (action) {
                        case PLUS -> userCart.compute(id, (k, v) -> isNull(v) ? 1 : v + 1);
                        case MINUS -> userCart.compute(id, (k, v) -> (isNull(v) || v == 0) ? 0 : v - 1);
                        case DELETE -> userCart.remove(id);
                        default -> log.info("not found action");
                    }
                    return Mono.empty();
                });
    }

    @Override
    public Flux<ItemDto> getCart() {
        return securityService.getCurrentUserId()
                .flatMapMany(userId -> {
                    Map<Long, Integer> userCart = cart.getOrDefault(userId, new HashMap<>());

                    return Flux.fromIterable(userCart.entrySet())
                            .flatMap(entry -> {
                                Long itemId = entry.getKey();
                                Integer count = entry.getValue();

                                return itemService.getItemById(itemId)
                                        .map(item -> ItemDto.builder()
                                                .id(item.getId())
                                                .title(item.getTitle())
                                                .description(item.getDescription())
                                                .imgPath(item.getImgPath())
                                                .price(item.getPrice())
                                                .count(count)
                                                .build());
                            });
                });
    }

    @Override
    public Mono<Map<Long, Integer>> getCartItemsWithCounts() {
        return securityService.getCurrentUserId()
                .map(userId -> new HashMap<>(cart.getOrDefault(userId, new HashMap<>())));
    }

    @Override
    public Mono<Void> clearCart() {
        return securityService.getCurrentUserId()
                .doOnSuccess(cart::remove)
                .then();
    }
}
