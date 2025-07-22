package com.novik.intershop.service;

import com.novik.intershop.dto.ItemDto;
import com.novik.intershop.mapper.ItemMapper;
import com.novik.intershop.repository.ItemRepository;
import com.novik.intershop.utils.SortType;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

import static com.novik.intershop.utils.SortType.*;


@Service
@RequiredArgsConstructor
public class ItemServiceImpl implements ItemService {

    private final ItemRepository itemRepository;
    private final ItemMapper itemMapper;


    @Override
    public Flux<ItemDto> findAllItemsPagingAndSorting(String search, SortType sortType, Integer pageSize, Integer pageNumber) {

        int offset = Math.max(0, (pageNumber - 1) * pageSize);
        String sortColumn = resolveSortColumn(sortType);

        return itemRepository
                .searchAllPagingAndSorting(search, sortColumn, pageSize, offset)
                .map(itemMapper::toItemDto);
    }

    @Override
    public Mono<ItemDto> getItemById(Long itemId) {
        return itemRepository.findById(itemId)
                .map(itemMapper::toItemDto)
                .switchIfEmpty(Mono.empty());
    }

    private Pageable resolvePageable(SortType sortType, Integer pageSize, Integer pageNumber) {
        return switch (sortType) {
            case NO -> PageRequest.of(pageNumber, pageSize);
            case ALPHA -> PageRequest.of(pageNumber, pageSize, Sort.by(Sort.Direction.ASC, "title"));
            case PRICE -> PageRequest.of(pageNumber, pageSize, Sort.by(Sort.Direction.ASC, "price"));
        };
    }

    @Override
    public Flux<ItemDto> findAllItemsByIds(List<Long> itemIds) {

        return itemRepository.findAllByIdIn(itemIds)
                .map(itemMapper::toItemDto);
    }

    private String resolveSortColumn(SortType sortType) {
        return switch (sortType) {
            case NO -> "id";
            case ALPHA -> "title";
            case PRICE -> "price";
        };
    }
}
