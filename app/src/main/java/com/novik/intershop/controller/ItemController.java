package com.novik.intershop.controller;

import com.novik.intershop.dto.ItemDto;
import com.novik.intershop.service.CartService;
import com.novik.intershop.service.ItemService;
import com.novik.intershop.utils.Action;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;


@Controller
@RequestMapping("/items")
@RequiredArgsConstructor
public class ItemController {

    private final ItemService itemService;
    private final CartService cartService;

    @GetMapping("/{id}")
    public String showItemDetails(
            @PathVariable("id") Long itemId,
            Model model) {

        ItemDto item = itemService.getItemById(itemId);
        model.addAttribute("item", item);

        return "item";
    }

    @PostMapping("/{id}")
    public String changeItemCountInCart(
            @PathVariable("id") Long itemId,
            @RequestParam String action) {
        cartService.changeItemCountInCart(itemId, Action.getAction(action));

        return "redirect:/items/" + itemId;
    }
}
