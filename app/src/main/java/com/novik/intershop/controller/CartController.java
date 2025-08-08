package com.novik.intershop.controller;

import com.novik.intershop.dto.ItemDto;
import com.novik.intershop.service.CartService;
import com.novik.intershop.utils.Action;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;

@Controller
@RequestMapping("/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @GetMapping("/items")
    public Mono<String> showCart(Model model) {

        Flux<ItemDto> items = cartService.getCart();

        Mono<BigDecimal> total = items
                .map(item -> item.getPrice().multiply(new BigDecimal(item.getCount())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Mono<Boolean> isEmptyCart = items
                .hasElements()
                .map(hasElement -> !hasElement);

        return total.zipWith(isEmptyCart, (t, e) -> {
            model.addAttribute("items", items);
            model.addAttribute("total", t);
            model.addAttribute("empty", e);
            return "cart";
        });
    }

    @PostMapping("/items/{id}")
    public Mono<String> changeItemCountInCart(
            @PathVariable("id") Long id,
            ServerWebExchange exchange) {

        return exchange.getFormData()
                .flatMap(formData -> {
                    String action = formData.getFirst("action");
                    if (action == null) {
                        return Mono.error(new IllegalArgumentException("Action parameter is required"));
                    }
                    return cartService.changeItemCountInCart(id, Action.getAction(action))
                            .thenReturn("redirect:/cart/items");
                });
    }
}
