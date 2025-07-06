package com.novik.intershop.controller;

import com.novik.intershop.dto.ItemDto;
import com.novik.intershop.service.CartService;
import com.novik.intershop.service.ItemService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;

@Controller
@RequestMapping("/items")
@RequiredArgsConstructor
public class ItemController {

    private final ItemService itemService;
    private final CartService cartService;

    @PostMapping
    public String addItem(@RequestParam String title,
                          @RequestParam(required = false) String description,
                          @RequestPart MultipartFile img,
                          @RequestParam(required = false, defaultValue = "0") Integer count,
                          @RequestParam(required = false, defaultValue = "0,00") BigDecimal price) {


        Long itemId = itemService.addItem(title, description, img, price);
        return "redirect:/items/" + itemId;
    }

    @GetMapping("/{id}")
    public String getItemById(
            @PathVariable("id") Long itemId,
            Model model) {

        ItemDto item = itemService.getItemById(itemId);
        model.addAttribute("item", item);

        return "item";
    }
}
