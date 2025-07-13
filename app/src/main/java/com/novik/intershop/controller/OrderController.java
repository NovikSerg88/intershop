package com.novik.intershop.controller;

import com.novik.intershop.dto.OrderDto;
import com.novik.intershop.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @GetMapping("/orders")
    public String showAllOrders(Model model) {
        List<OrderDto> orders = orderService.findOrders();
        model.addAttribute("orders", orders);
        return "orders";
    }

    @GetMapping("/orders/{id}")
    public String showOrderDetails(
            @PathVariable Long id,
            @RequestParam(required = false) Boolean newOrder,
            Model model
    ) {
        OrderDto order = orderService.findOrderById(id);
        model.addAttribute("order", order);
        model.addAttribute("newOrder", newOrder != null && newOrder);
        return "order";
    }

    @PostMapping("/buy")
    public String buy() {
        Long orderId = orderService.createOrderFromCart();
        return "redirect:/orders/" + orderId + "?newOrder=true";
    }
}
