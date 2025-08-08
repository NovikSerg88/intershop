package com.novik.intershop.service;

import com.novik.intershop.dto.ItemDto;
import com.novik.intershop.entity.Item;
import com.novik.intershop.mapper.ItemMapper;
import com.novik.intershop.repository.ItemRepository;
import com.novik.intershop.utils.SortType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ItemServiceTest {

    @Mock
    private ItemRepository itemRepository;

    @Mock
    private ItemMapper itemMapper;

    @InjectMocks
    private ItemServiceImpl itemService;

    @Test
    void findAllItemsPagingAndSorting_shouldReturnItemsWithPagingAndSorting() {
        Item item1 = new Item(1L, "Item 1", "Description 1", "img1.jpg", new BigDecimal("100.00"));
        Item item2 = new Item(2L, "Item 2", "Description 2", "img2.jpg", new BigDecimal("200.00"));

        ItemDto itemDto1 = new ItemDto(1L, "Item 1", "Description 1", "img1.jpg", new BigDecimal("100.00"), 0);
        ItemDto itemDto2 = new ItemDto(2L, "Item 2", "Description 2", "img2.jpg", new BigDecimal("200.00"), 0);

        when(itemRepository.searchAllPagingAndSorting(anyString(), anyString(), anyInt(), anyInt()))
                .thenReturn(Flux.just(item1, item2));
        when(itemMapper.toItemDto(item1)).thenReturn(itemDto1);
        when(itemMapper.toItemDto(item2)).thenReturn(itemDto2);

        StepVerifier.create(itemService.findAllItemsPagingAndSorting("", SortType.ALPHA, 10, 1))
                .expectNext(itemDto1)
                .expectNext(itemDto2)
                .verifyComplete();

        verify(itemRepository).searchAllPagingAndSorting("", "title", 10, 0);
    }

    @Test
    void getItemById_shouldReturnItemWhenExists() {
        Item item = new Item(1L, "Item", "Description", "img.jpg", new BigDecimal("100.00"));
        ItemDto itemDto = new ItemDto(1L, "Item", "Description", "img.jpg", new BigDecimal("100.00"), 0);

        when(itemRepository.findById(1L)).thenReturn(Mono.just(item));
        when(itemMapper.toItemDto(item)).thenReturn(itemDto);

        StepVerifier.create(itemService.getItemById(1L))
                .expectNext(itemDto)
                .verifyComplete();

        verify(itemRepository).findById(1L);
    }

    @Test
    void getItemById_shouldReturnEmptyWhenNotFound() {
        when(itemRepository.findById(1L)).thenReturn(Mono.empty());

        StepVerifier.create(itemService.getItemById(1L))
                .verifyComplete();

        verify(itemRepository).findById(1L);
    }

    @Test
    void findAllItemsByIds_shouldReturnItemsForGivenIds() {
        Item item1 = new Item(1L, "Item 1", "Description 1", "img1.jpg", new BigDecimal("100.00"));
        Item item2 = new Item(2L, "Item 2", "Description 2", "img2.jpg", new BigDecimal("200.00"));

        ItemDto itemDto1 = new ItemDto(1L, "Item 1", "Description 1", "img1.jpg", new BigDecimal("100.00"), 0);
        ItemDto itemDto2 = new ItemDto(2L, "Item 2", "Description 2", "img2.jpg", new BigDecimal("200.00"), 0);

        when(itemRepository.findAllByIdIn(List.of(1L, 2L))).thenReturn(Flux.just(item1, item2));
        when(itemMapper.toItemDto(item1)).thenReturn(itemDto1);
        when(itemMapper.toItemDto(item2)).thenReturn(itemDto2);

        StepVerifier.create(itemService.findAllItemsByIds(List.of(1L, 2L)))
                .expectNext(itemDto1)
                .expectNext(itemDto2)
                .verifyComplete();

        verify(itemRepository).findAllByIdIn(List.of(1L, 2L));
    }

    @Test
    void resolvePageable_shouldReturnCorrectPageableForNoSort() {
        Pageable result = itemService.resolvePageable(SortType.NO, 10, 1);

        assertFalse(result.getSort().isSorted());
        assertEquals(10, result.getPageSize());
        assertEquals(1, result.getPageNumber());
    }

    @Test
    void resolvePageable_shouldReturnCorrectPageableForAlphaSort() {
        Pageable result = itemService.resolvePageable(SortType.ALPHA, 5, 2);

        assertTrue(result.getSort().isSorted());
        assertEquals(Sort.Direction.ASC, result.getSort().getOrderFor("title").getDirection());
        assertEquals(5, result.getPageSize());
        assertEquals(2, result.getPageNumber());
    }

    @Test
    void resolvePageable_shouldReturnCorrectPageableForPriceSort() {
        Pageable result = itemService.resolvePageable(SortType.PRICE, 20, 0);

        assertTrue(result.getSort().isSorted());
        assertEquals(Sort.Direction.ASC, result.getSort().getOrderFor("price").getDirection());
        assertEquals(20, result.getPageSize());
        assertEquals(0, result.getPageNumber());
    }

    @Test
    void resolveSortColumn_shouldReturnCorrectColumnForEachSortType() {
        assertEquals("id", itemService.resolveSortColumn(SortType.NO));
        assertEquals("title", itemService.resolveSortColumn(SortType.ALPHA));
        assertEquals("price", itemService.resolveSortColumn(SortType.PRICE));
    }
}