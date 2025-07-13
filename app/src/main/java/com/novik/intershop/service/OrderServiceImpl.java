package com.novik.intershop.service;

import com.novik.intershop.dto.OrderDto;
import com.novik.intershop.entity.Item;
import com.novik.intershop.entity.Order;
import com.novik.intershop.entity.OrderItem;
import com.novik.intershop.exception.NotFoundException;
import com.novik.intershop.mapper.OrderMapper;
import com.novik.intershop.repository.ItemRepository;
import com.novik.intershop.repository.OrderItemRepository;
import com.novik.intershop.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final CartService cartService;
    private final ItemRepository itemRepository;
    private final OrderMapper orderMapper;

    @Override
    @Transactional(readOnly = true)
    public List<OrderDto> findOrders() {
        return orderRepository.findAll().stream()
                .map(orderMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public OrderDto findOrderById(Long id) {
        return orderRepository.findById(id)
                .map(orderMapper::toDto)
                .orElseThrow(() -> new NotFoundException("Order not found with id: " + id));
    }

    @Override
    @Transactional
    public Long createOrderFromCart() {
        Map<Long, Integer> cartItems = cartService.getCartItemsWithCounts();
        if (cartItems.isEmpty()) {
            throw new IllegalStateException("Cannot create order from empty cart");
        }

        BigDecimal totalAmount = cartItems.entrySet().stream()
                .map(entry -> {
                    Item item = itemRepository.getReferenceById(entry.getKey());
                    return item.getPrice().multiply(BigDecimal.valueOf(entry.getValue()));
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);


        Order order = new Order();
        order.setTotalAmount(totalAmount);
        order = orderRepository.saveAndFlush(order);

        Order finalOrder = order;

        List<OrderItem> orderItems = cartItems.entrySet().stream()
                .map(entry -> {
                    Item item = itemRepository.getReferenceById(entry.getKey());

                    OrderItem orderItem = new OrderItem();
                    orderItem.setOrder(finalOrder);
                    orderItem.setItemId(item.getId());
                    orderItem.setTitle(item.getTitle());
                    orderItem.setDescription(item.getDescription());
                    orderItem.setImgPath(item.getImgPath());
                    orderItem.setQuantity(entry.getValue());
                    orderItem.setPriceAtOrder(item.getPrice());
                    return orderItem;
                })
                .toList();

        orderItemRepository.saveAllAndFlush(orderItems);
        cartService.clearCart();

        return order.getId();
    }
}
