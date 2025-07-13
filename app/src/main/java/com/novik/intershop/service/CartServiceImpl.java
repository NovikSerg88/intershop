package com.novik.intershop.service;

import com.novik.intershop.dto.ItemDto;
import com.novik.intershop.exception.NotFoundException;
import com.novik.intershop.utils.Action;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.stream.Collectors;

import static java.util.Objects.isNull;

@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private final Map<Long, Integer> cart = new ConcurrentHashMap<>();

    private final ItemService itemService;

    @Override
    public void changeItemCountInCart(Long id, Action action) {
        switch (action) {
            case PLUS -> cart.compute(id, (k, v) -> isNull(v) ? 1 : v + 1);
            case MINUS -> cart.compute(id, (k, v) -> (isNull(v) || v == 0) ? 0 : v - 1);
            case DELETE -> cart.remove(id);
            default -> throw new NotFoundException("Действия: " + action + " не существует");
        }
    }

    @Override
    public List<ItemDto> getCart() {
        Map<Long, ItemDto> itemsMap = itemService.findAllItemsById(new ArrayList<>(cart.keySet()))
                .stream()
                .collect(Collectors.toMap(ItemDto::getId, Function.identity()));

        return cart.entrySet().stream()
                .map(entry -> {
                    ItemDto item = itemsMap.get(entry.getKey());
                    item.setCount(entry.getValue());
                    return item;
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
