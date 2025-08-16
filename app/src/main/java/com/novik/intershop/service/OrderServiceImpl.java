package com.novik.intershop.service;

import com.novik.intershop.dto.ItemDto;
import com.novik.intershop.dto.OrderDto;
import com.novik.intershop.entity.Order;
import com.novik.intershop.entity.OrderItem;
import com.novik.intershop.exception.BusinessException;
import com.novik.intershop.exception.NotFoundException;
import com.novik.intershop.mapper.OrderMapper;
import com.novik.intershop.repository.OrderItemRepository;
import com.novik.intershop.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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
@Slf4j
public class OrderServiceImpl implements OrderService {

    private final OrderMapper orderMapper;
    private final CartService cartService;
    private final ItemService itemService;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final PaymentService paymentService;
    private final SecurityService securityService;

    @Override
    @Transactional
    public Mono<Long> createOrderFromCart() {
        return securityService.getCurrentUserId()
                .flatMap(userId -> cartService.getCartItemsWithCounts()
                        .doOnNext(items -> log.info("Creating order from cart for user {} with {} items", userId, items.size()))
                        .filter(cartItems -> !cartItems.isEmpty())
                        .switchIfEmpty(Mono.error(new BusinessException("Cannot create order from empty cart", "EMPTY_CART")))
                        .flatMap(cartItems -> processCartItems(cartItems))
                        .doOnSuccess(orderId -> log.info("Order {} created successfully", orderId))
                        .doOnError(e -> log.error("Failed to create order", e)));
    }

    private Mono<Long> processCartItems(Map<Long, Integer> cartItems) {
        List<Mono<ItemDto>> itemMonos = cartItems.keySet().stream()
                .map(itemService::getItemById)
                .collect(Collectors.toList());

        return Flux.merge(itemMonos)
                .collectList()
                .flatMap(items -> {
                    if (items.size() != cartItems.size()) {
                        return Mono.error(new BusinessException("Some items in cart are no longer available", "INVALID_ITEMS"));
                    }

                    Map<Long, ItemDto> itemsMap = items.stream()
                            .collect(Collectors.toMap(ItemDto::getId, Function.identity()));

                    BigDecimal totalAmount = calculateTotalAmount(cartItems, itemsMap);

                    return processPaymentAndCreateOrder(cartItems, itemsMap, totalAmount);
                });
    }

    private BigDecimal calculateTotalAmount(Map<Long, Integer> cartItems, Map<Long, ItemDto> itemsMap) {
        return cartItems.entrySet().stream()
                .map(entry -> {
                    ItemDto item = itemsMap.get(entry.getKey());
                    return item.getPrice().multiply(BigDecimal.valueOf(entry.getValue()));
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private Mono<Long> processPaymentAndCreateOrder(Map<Long, Integer> cartItems,
                                                    Map<Long, ItemDto> itemsMap,
                                                    BigDecimal totalAmount) {
        return paymentService.checkBalance()
                .flatMap(balance -> {
                    if (balance.compareTo(totalAmount) < 0) {
                        return Mono.error(new BusinessException("Insufficient funds", "INSUFFICIENT_FUNDS"));
                    }

                    return paymentService.pay(totalAmount)
                            .flatMap(paymentSuccess -> {
                                if (!paymentSuccess) {
                                    return Mono.error(new BusinessException("Payment processing failed", "PAYMENT_FAILED"));
                                }

                                return createOrderAndItems(cartItems, itemsMap, totalAmount);
                            });
                });
    }

    private Mono<Long> createOrderAndItems(Map<Long, Integer> cartItems,
                                           Map<Long, ItemDto> itemsMap,
                                           BigDecimal totalAmount) {
        Order order = new Order();
        order.setTotalAmount(totalAmount);

        return orderRepository.save(order)
                .flatMap(savedOrder -> {
                    List<OrderItem> orderItems = createOrderItems(cartItems, itemsMap, savedOrder.getId());
                    return orderItemRepository.saveAll(orderItems)
                            .then(cartService.clearCart())
                            .thenReturn(savedOrder.getId());
                });
    }

    private List<OrderItem> createOrderItems(Map<Long, Integer> cartItems,
                                             Map<Long, ItemDto> itemsMap,
                                             Long orderId) {
        return cartItems.entrySet().stream()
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
    }

    @Override
    public Flux<OrderDto> findOrders() {
        return orderRepository.findAll()
                .flatMap(this::enrichOrderWithItems)
                .onErrorResume(e -> {
                    log.error("Failed to fetch orders", e);
                    return Flux.error(new BusinessException("Failed to retrieve orders", "ORDER_FETCH_ERROR"));
                });
    }

    private Mono<OrderDto> enrichOrderWithItems(Order order) {
        return orderItemRepository.findByOrderId(order.getId())
                .collectList()
                .flatMap(orderItems -> {
                    if (orderItems.isEmpty()) {
                        return Mono.just(orderMapper.toDto(order, Collections.emptyList()));
                    }

                    List<Long> itemIds = orderItems.stream()
                            .map(OrderItem::getItemId)
                            .collect(Collectors.toList());

                    return fetchItemsAndMapToDto(order, orderItems, itemIds);
                });
    }

    private Mono<OrderDto> fetchItemsAndMapToDto(Order order,
                                                 List<OrderItem> orderItems,
                                                 List<Long> itemIds) {
        return itemService.findAllItemsByIds(itemIds)
                .collectList()
                .map(items -> {
                    Map<Long, ItemDto> itemsMap = items.stream()
                            .collect(Collectors.toMap(ItemDto::getId, Function.identity()));

                    List<ItemDto> orderItemDtos = mapOrderItemsToDtos(orderItems, itemsMap);
                    return orderMapper.toDto(order, orderItemDtos);
                });
    }

    private List<ItemDto> mapOrderItemsToDtos(List<OrderItem> orderItems,
                                              Map<Long, ItemDto> itemsMap) {
        return orderItems.stream()
                .map(oi -> {
                    ItemDto itemDto = itemsMap.get(oi.getItemId());
                    if (itemDto == null) {
                        itemDto = new ItemDto();
                        itemDto.setId(oi.getItemId());
                        itemDto.setTitle("[Deleted Item]");
                        itemDto.setPrice(BigDecimal.ZERO);
                    }
                    return orderMapper.orderItemToItemDto(oi, itemDto);
                })
                .collect(Collectors.toList());
    }

    @Override
    public Mono<OrderDto> findOrderById(Long orderId) {
        return orderRepository.findById(orderId)
                .switchIfEmpty(Mono.error(new NotFoundException("Order with id " + orderId + " not found")))
                .flatMap(order -> fetchOrderDetails(order))
                .onErrorResume(e -> {
                    log.error("Error fetching order {}", orderId, e);
                    return Mono.error(e instanceof NotFoundException ? e :
                            new BusinessException("Failed to fetch order details", "ORDER_FETCH_ERROR"));
                });
    }

    private Mono<OrderDto> fetchOrderDetails(Order order) {
        return orderItemRepository.findByOrderId(order.getId())
                .collectList()
                .flatMap(orderItems -> {
                    if (orderItems.isEmpty()) {
                        log.debug("Order {} has no items", order.getId());
                        return Mono.just(orderMapper.toDto(order, Collections.emptyList()));
                    }
                    return enrichOrderItems(order, orderItems);
                });
    }

    private Mono<OrderDto> enrichOrderItems(Order order, List<OrderItem> orderItems) {
        List<Long> itemIds = extractItemIds(orderItems);

        return itemService.findAllItemsByIds(itemIds)
                .collectList()
                .map(items -> {
                    Map<Long, ItemDto> itemsMap = createItemsMap(items);
                    List<ItemDto> orderItemDtos = mapOrderItems(orderItems, itemsMap);
                    return orderMapper.toDto(order, orderItemDtos);
                });
    }

    private List<Long> extractItemIds(List<OrderItem> orderItems) {
        return orderItems.stream()
                .map(OrderItem::getItemId)
                .distinct()
                .collect(Collectors.toList());
    }

    private Map<Long, ItemDto> createItemsMap(List<ItemDto> items) {
        return items.stream()
                .collect(Collectors.toMap(ItemDto::getId, Function.identity()));
    }

    private List<ItemDto> mapOrderItems(List<OrderItem> orderItems, Map<Long, ItemDto> itemsMap) {
        return orderItems.stream()
                .map(oi -> {
                    ItemDto itemDto = itemsMap.getOrDefault(oi.getItemId(), createMissingItemDto(oi));
                    return orderMapper.orderItemToItemDto(oi, itemDto);
                })
                .collect(Collectors.toList());
    }

    private ItemDto createMissingItemDto(OrderItem orderItem) {
        return ItemDto.builder()
                .id(orderItem.getItemId())
                .title("[Deleted Product]")
                .description("This product is no longer available")
                .price(orderItem.getPriceAtOrder())
                .build();
    }
}

