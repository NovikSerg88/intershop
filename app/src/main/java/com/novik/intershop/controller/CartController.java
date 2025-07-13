package com.novik.intershop.controller;

import com.novik.intershop.dto.ItemDto;
import com.novik.intershop.service.CartService;
import com.novik.intershop.utils.Action;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@Controller
@RequestMapping("/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @GetMapping("/items")
    public String showCart(Model model) {

        List<ItemDto> items = cartService.getCart();

        BigDecimal total = items.stream()
                .map(itemDto -> itemDto.getPrice().multiply(new BigDecimal(itemDto.getCount())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        model.addAttribute("items", items);
        model.addAttribute("total", total);
        model.addAttribute("empty", items.isEmpty());

        return "cart";
    }

    @PostMapping("/items/{id}")
    public String changeItemCountInCart(@PathVariable("id") Long id,
                                        @RequestParam String action) {
        cartService.changeItemCountInCart(id, Action.getAction(action));

        return "redirect:/cart/items";
    }
}
