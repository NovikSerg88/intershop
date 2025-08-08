package com.novik.intershop.service;

import com.novik.intershop.dto.ItemDto;
import com.novik.intershop.utils.SortType;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;


public interface ItemService {

    Flux<ItemDto> findAllItemsPagingAndSorting(String search, SortType sort, Integer pageSize, Integer pageNumber);

    Mono<ItemDto> getItemById(Long itemId);

    public Flux<ItemDto> findAllItemsByIds(List<Long> itemIds);
}
