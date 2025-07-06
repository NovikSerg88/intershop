package com.novik.intershop.service;

import com.novik.intershop.dto.ItemDto;
import com.novik.intershop.utils.Action;

import java.util.List;

public interface CartService {
    void changeItemCountInCart(Long id, Action action);

    List<ItemDto> getCart();
}
