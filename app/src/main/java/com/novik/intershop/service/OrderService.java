package com.novik.intershop.service;

import com.novik.intershop.dto.OrderDto;

import java.util.List;

public interface OrderService {

    List<OrderDto> findOrders();

    OrderDto findOrderById(Long id);

    Long createOrderFromCart();
}
