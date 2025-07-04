package com.novik.intershop.mapper;

import com.novik.intershop.dto.ItemDto;
import com.novik.intershop.entity.Item;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface ItemMapper {
    ItemDto toItemDto(Item item);

    List<ItemDto> toItemDtos(List<Item> items);
}
