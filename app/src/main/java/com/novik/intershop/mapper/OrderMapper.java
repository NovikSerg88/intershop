package com.novik.intershop.mapper;

import com.novik.intershop.dto.ItemDto;
import com.novik.intershop.dto.OrderDto;
import com.novik.intershop.entity.Order;
import com.novik.intershop.entity.OrderItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.List;

@Mapper(componentModel = "spring")
public interface OrderMapper {

    @Mapping(target = "orderItems", source = "orderItems", qualifiedByName = "orderItemsToItemDtos")
    OrderDto toDto(Order order);

    @Named("orderItemsToItemDtos")
    default List<ItemDto> orderItemsToItemDtos(List<OrderItem> orderItems) {
        return orderItems.stream()
                .map(this::orderItemToItemDto)
                .toList();
    }

    @Mapping(target = "id", source = "itemId")
    @Mapping(target = "title", source = "title")
    @Mapping(target = "description", source = "description")
    @Mapping(target = "imgPath", source = "imgPath")
    @Mapping(target = "price", source = "priceAtOrder")
    @Mapping(target = "count", source = "quantity")
    ItemDto orderItemToItemDto(OrderItem orderItem);
}
