package com.novik.intershop.service;

import com.novik.intershop.dto.ItemDto;
import com.novik.intershop.exception.NotFoundException;
import com.novik.intershop.utils.Action;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

import static java.util.Objects.isNull;

@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private final Map<Long, Integer> cart = new ConcurrentHashMap<>();

    private final ItemService itemService;

    @Override
    public Mono<Void> changeItemCountInCart(Long id, Action action) {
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
    public List<ItemDto> getCart() {
        return cart.entrySet().stream()
                .map(entry -> {
                    ItemDto item = itemService.getItemById(entry.getKey());

                    return ItemDto.builder()
                            .id(item.getId())
                            .title(item.getTitle())
                            .description(item.getDescription())
                            .imgPath(item.getImgPath())
                            .price(item.getPrice())
                            .count(entry.getValue())
                            .build();
                })
                .collect(Collectors.toList());
    }


    @Override
    public Map<Long, Integer> getCartItemsWithCounts() {
        return new HashMap<>(cart);
    }

    @Override
    public void clearCart() {
        cart.clear();
    }
}
