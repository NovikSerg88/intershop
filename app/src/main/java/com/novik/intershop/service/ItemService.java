package com.novik.intershop.service;

import com.novik.intershop.dto.ItemDto;
import com.novik.intershop.utils.SortType;

import java.util.List;

public interface ItemService {

    List<ItemDto> findAllItemsPagingAndSorting(String search, SortType sort, Integer pageSize, Integer pageNumber);

    ItemDto getItemById(Long itemId);

    List<ItemDto> findAllItemsById(List<Long> itemIds);

}
