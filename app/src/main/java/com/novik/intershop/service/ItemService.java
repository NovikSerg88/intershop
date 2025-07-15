package com.novik.intershop.service;

import com.novik.intershop.dto.ItemDto;
import com.novik.intershop.utils.SortType;
import reactor.core.publisher.Flux;


public interface ItemService {

    Flux<ItemDto> findAllItemsPagingAndSorting(String search, SortType sort, Integer pageSize, Integer pageNumber);

    ItemDto getItemById(Long itemId);
}
