package com.novik.intershop.mapper;

import com.novik.intershop.dto.ItemDto;
import com.novik.intershop.entity.Item;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;


@Mapper(componentModel = "spring")
public interface ItemMapper {
    @Mapping(target = "count", ignore = true)
    ItemDto toItemDto(Item item);

}
