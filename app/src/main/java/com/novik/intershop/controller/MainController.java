package com.novik.intershop.controller;

import com.novik.intershop.dto.ItemDto;
import com.novik.intershop.dto.PagingDto;
import com.novik.intershop.service.CartService;
import com.novik.intershop.service.ItemService;
import com.novik.intershop.utils.Action;
import com.novik.intershop.utils.SortType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;



@Controller
@RequestMapping("/main")
@RequiredArgsConstructor
public class MainController {

    private final ItemService itemService;
    private final CartService cartService;

    @GetMapping("/items")
    public Mono<String> showItems(@RequestParam(required = false) String search,
                                  @RequestParam(defaultValue = "NO") SortType sort,
                                  @RequestParam(defaultValue = "1") Integer pageNumber,
                                  @RequestParam(defaultValue = "10") Integer pageSize,
                                  Model model) {

        Flux<ItemDto> items = itemService.findAllItemsPagingAndSorting(search, sort, pageSize, pageNumber);

        return items.collectList()
                .flatMap(list -> {
                    model.addAttribute("items", list);
                    model.addAttribute("search", search);
                    model.addAttribute("sort", sort);
                    return items.count();
                })
                .map(total -> {
                    model.addAttribute("paging", new PagingDto(pageNumber, pageSize, total));
                    return "main";
                });
    }

    @PostMapping("/items/{id}")
    public Mono<String> changeItemCountInCart(@PathVariable("id") Long id,
                                              @RequestParam String action) {
        return cartService.changeItemCountInCart(id, Action.getAction(action))
                .thenReturn("redirect:/main/items");
    }
}
