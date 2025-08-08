package com.novik.intershop.service;

import com.novik.intershop.dto.ItemDto;
import com.novik.intershop.exception.NotFoundException;
import com.novik.intershop.utils.Action;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static java.util.Objects.isNull;

@Service
@RequiredArgsConstructor
@Slf4j
public class CartServiceImpl implements CartService {

    private final Map<Long, Integer> cart = new ConcurrentHashMap<>();

    private final ItemService itemService;

    @Override
    public Mono<Void> changeItemCountInCart(Long id, Action action) {
        log.info("Изменение корзины: id={}, action={}", id, action);
        return Mono.fromCallable(() -> {
                    switch (action) {
                        case PLUS:
                            cart.compute(id, (k, v) -> (isNull(v)) ? 1 : v + 1);
                            break;
                        case MINUS:
                            cart.compute(id, (k, v) -> (isNull(v) || v == 0) ? 0 : v - 1);
                            break;
                        case DELETE:
                            cart.remove(id);
                            break;
                        default:
                            throw new NotFoundException("Действия: " + action + " не существует");
                    }
                    return true;
                })
                .then();
    }

    @Override
    public Flux<ItemDto> getCart() {
        return Flux.fromIterable(cart.entrySet())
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
    }

    @Override
    public Mono<Map<Long, Integer>> getCartItemsWithCounts() {
        return Mono.just(new HashMap<>(cart));
    }

    @Override
    public Mono<Void> clearCart() {
        return Mono.fromRunnable(cart::clear);
    }
}
