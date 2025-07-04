package com.novik.intershop.service;

import com.novik.intershop.exception.NotFoundException;
import com.novik.intershop.utils.Action;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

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
            default -> new NotFoundException("Действия: " + action + " не существует");
        }
    }
}
