package com.novik.intershop.service;

import com.novik.intershop.utils.Action;

public interface CartService {
    void changeItemCountInCart(Long id, Action action);
}
