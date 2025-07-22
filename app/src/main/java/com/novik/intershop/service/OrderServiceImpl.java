package com.novik.intershop.service;

import com.novik.intershop.dto.ItemDto;
import com.novik.intershop.dto.OrderDto;
import com.novik.intershop.entity.Order;
import com.novik.intershop.entity.OrderItem;
import com.novik.intershop.exception.NotFoundException;
import com.novik.intershop.mapper.OrderMapper;
import com.novik.intershop.repository.OrderItemRepository;
import com.novik.intershop.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class OrderServiceImpl implements OrderService {

    private final OrderMapper orderMapper;
    private final CartService cartService;
    private final ItemService itemService;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;

    @Override
    @Transactional
    public Mono<Long> createOrderFromCart() {
        return cartService.getCartItemsWithCounts()
                .filter(cartItems -> !cartItems.isEmpty())
                .flatMap(cartItems -> {
                    List<Mono<ItemDto>> itemDtoMonos = cartItems.keySet().stream()
                            .map(itemService::getItemById)
                            .collect(Collectors.toList());

                    Mono<List<ItemDto>> itemsListMono = Flux.merge(itemDtoMonos)
                            .collectList();

                    return itemsListMono.flatMap(itemDtos -> {
                        Map<Long, ItemDto> itemsMap = itemDtos.stream()
                                .collect(Collectors.toMap(ItemDto::getId, dto -> dto));

                        BigDecimal totalAmount = cartItems.entrySet().stream()
                                .map(entry -> {
                                    ItemDto item = itemsMap.get(entry.getKey());
                                    return item.getPrice().multiply(BigDecimal.valueOf(entry.getValue()));
                                })
                                .reduce(BigDecimal.ZERO, BigDecimal::add);

                        Order order = new Order();
                        order.setTotalAmount(totalAmount);

                        return orderRepository.save(order)
                                .flatMap(savedOrder -> {
                                    Long orderId = savedOrder.getId();

                                    List<OrderItem> orderItems = cartItems.entrySet().stream()
                                            .map(entry -> {
                                                ItemDto item = itemsMap.get(entry.getKey());
                                                OrderItem orderItem = new OrderItem();
                                                orderItem.setOrderId(orderId);
                                                orderItem.setItemId(item.getId());
                                                orderItem.setTitle(item.getTitle());
                                                orderItem.setDescription(item.getDescription());
                                                orderItem.setImgPath(item.getImgPath());
                                                orderItem.setQuantity(entry.getValue());
                                                orderItem.setPriceAtOrder(item.getPrice());
                                                return orderItem;
                                            })
                                            .collect(Collectors.toList());

                                    return orderItemRepository.saveAll(orderItems)
                                            .then(cartService.clearCart())
                                            .thenReturn(orderId);
                                });
                    });
                });
    }

    @Override
    public Flux<OrderDto> findOrders() {
        return orderRepository.findAll()
                .flatMap(order -> orderItemRepository.findByOrderId(order.getId())
                        .collectList()
                        .flatMap(orderItems -> {
                            if (orderItems.isEmpty()) {
                                return Mono.just(orderMapper.toDto(order, Collections.emptyList()));
                            }

                            List<Long> itemIds = orderItems.stream()
                                    .map(OrderItem::getItemId)
                                    .collect(Collectors.toList());

                            return itemService.findAllItemsByIds(itemIds)
                                    .collectList()
                                    .map(items -> {
                                        Map<Long, ItemDto> itemsMap = items.stream()
                                                .collect(Collectors.toMap(ItemDto::getId, Function.identity()));

                                        List<ItemDto> orderItemDtos = orderItems.stream()
                                                .map(oi -> {
                                                    ItemDto itemDto = itemsMap.get(oi.getItemId());
                                                    return orderMapper.orderItemToItemDto(oi, itemDto);
                                                })
                                                .collect(Collectors.toList());

                                        return orderMapper.toDto(order, orderItemDtos);
                                    });
                        }));
    }

    @Override
    public Mono<OrderDto> findOrderById(Long orderId) {
        return orderRepository.findById(orderId)
                .switchIfEmpty(Mono.error(new NotFoundException("Order not found")))
                .flatMap(order -> orderItemRepository.findByOrderId(orderId)
                        .collectList()
                        .flatMap(orderItems -> {
                            if (orderItems.isEmpty()) {
                                return Mono.just(orderMapper.toDto(order, Collections.emptyList()));
                            }

                            List<Long> itemIds = orderItems.stream()
                                    .map(OrderItem::getItemId)
                                    .collect(Collectors.toList());

                            return itemService.findAllItemsByIds(itemIds)
                                    .collectList()
                                    .map(items -> {
                                        Map<Long, ItemDto> itemsMap = items.stream()
                                                .collect(Collectors.toMap(ItemDto::getId, Function.identity()));

                                        List<ItemDto> orderItemDtos = orderItems.stream()
                                                .map(oi -> orderMapper.orderItemToItemDto(oi, itemsMap.get(oi.getItemId())))
                                                .collect(Collectors.toList());

                                        return orderMapper.toDto(order, orderItemDtos);
                                    });
                        }));
    }
}

