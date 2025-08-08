package com.novik.intershop.controller;

import com.novik.intershop.exception.NotFoundException;
import com.novik.intershop.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;


@Controller
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @GetMapping("/orders")
    public Mono<String> showAllOrders(Model model) {
        return orderService.findOrders()
                .collectList()
                .doOnNext(orders -> model.addAttribute("orders", orders))
                .thenReturn("orders");
    }

    @GetMapping("/orders/{id}")
    public Mono<String> showOrderDetails(
            @PathVariable Long id,
            @RequestParam(required = false) Boolean newOrder,
            Model model
    ) {
        return orderService.findOrderById(id)
                .flatMap(order -> {
                    model.addAttribute("order", order);
                    model.addAttribute("newOrder", Boolean.TRUE.equals(newOrder));
                    return Mono.just("order");
                })
                .switchIfEmpty(Mono.error(new NotFoundException("Order not found")));
    }

    @PostMapping("/buy")
    public Mono<String> buy() {
        return orderService.createOrderFromCart()
                .flatMap(orderId -> Mono.just("redirect:/orders/" + orderId + "?newOrder=true"));
    }
}
