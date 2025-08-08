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


    @Mapping(target = "orderItems", source = "orderItems")
    OrderDto toDto(Order order, List<ItemDto> orderItems);

    @Mapping(target = "id", source = "itemDto.id")
    @Mapping(target = "title", source = "itemDto.title")
    @Mapping(target = "description", source = "itemDto.description")
    @Mapping(target = "imgPath", source = "itemDto.imgPath")
    @Mapping(target = "price", source = "itemDto.price")
    @Mapping(target = "count", source = "orderItem.quantity")
    ItemDto orderItemToItemDto(OrderItem orderItem, ItemDto itemDto);
}
