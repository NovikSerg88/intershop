package com.novik.intershop.controller;

import com.novik.intershop.service.CartService;
import com.novik.intershop.service.ItemService;
import com.novik.intershop.utils.Action;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;


@Controller
@RequestMapping("/items")
@RequiredArgsConstructor
public class ItemController {

    private final ItemService itemService;
    private final CartService cartService;

    @GetMapping("/{id}")
    public Mono<String> showItemDetails(
            @PathVariable("id") Long itemId,
            Model model) {

        return itemService.getItemById(itemId)
                .doOnNext(item -> model.addAttribute("item", item))
                .thenReturn("item");
    }

    @PostMapping("/{id}")
    public Mono<String> changeItemCountInCart(
            @PathVariable("id") Long itemId,
            @RequestParam String action) {

        return cartService.changeItemCountInCart(itemId, Action.getAction(action))
                .thenReturn("redirect:/items/" + itemId);
    }
}
