/*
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
import org.springframework.data.domain.*;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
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
    void findAllItemsPagingAndSorting_shouldReturnSortedItems() {
        String search = "test";
        SortType sort = SortType.ALPHA;
        int pageSize = 10;
        int pageNumber = 1;

        Pageable pageable = PageRequest.of(pageNumber - 1, pageSize, Sort.by(Sort.Direction.ASC, "title"));

        Page<Item> mockPage = new PageImpl<>(List.of(new Item(), new Item()));

        when(itemRepository.searchAllPagingAndSorting(eq(search), eq(pageable)))
                .thenReturn(mockPage);
        when(itemMapper.toItemDto(any(Item.class)))
                .thenReturn(new ItemDto());

        List<ItemDto> result = itemService.findAllItemsPagingAndSorting(search, sort, pageSize, pageNumber);

        assertEquals(2, result.size());
        verify(itemRepository).searchAllPagingAndSorting(search, pageable);
        verify(itemMapper, times(2)).toItemDto(any(Item.class));
    }

    @Test
    void findAllItemsPagingAndSorting_withNoSort_shouldReturnUnsortedItems() {
        Pageable pageable = PageRequest.of(0, 10);
        when(itemRepository.searchAllPagingAndSorting(anyString(), eq(pageable)))
                .thenReturn(new PageImpl<>(List.of(new Item())));

        List<ItemDto> result = itemService.findAllItemsPagingAndSorting("", SortType.NO, 10, 1);

        assertNotNull(result);
        verify(itemRepository).searchAllPagingAndSorting("", pageable);
    }

    @Test
    void findAllItemsPagingAndSorting_withPriceSort_shouldReturnPriceSortedItems() {
        Pageable pageable = PageRequest.of(0, 5, Sort.by(Sort.Direction.ASC, "price"));
        when(itemRepository.searchAllPagingAndSorting(isNull(), eq(pageable)))
                .thenReturn(new PageImpl<>(List.of(new Item())));

        List<ItemDto> result = itemService.findAllItemsPagingAndSorting(null, SortType.PRICE, 5, 1);

        assertNotNull(result);
        verify(itemRepository).searchAllPagingAndSorting(null, pageable);
    }

    @Test
    void getItemById_shouldReturnItemDtoWhenExists() {
        Long itemId = 1L;
        Item item = new Item();
        item.setId(itemId);
        ItemDto itemDto = new ItemDto();
        itemDto.setId(itemId);

        when(itemRepository.findById(itemId)).thenReturn(Optional.of(item));
        when(itemMapper.toItemDto(item)).thenReturn(itemDto);

        ItemDto result = itemService.getItemById(itemId);

        assertNotNull(result);
        assertEquals(itemId, result.getId());
        verify(itemRepository).findById(itemId);
        verify(itemMapper).toItemDto(item);
    }

    @Test
    void getItemById_shouldReturnNullWhenNotExists() {
        Long itemId = 999L;
        when(itemRepository.findById(itemId)).thenReturn(Optional.empty());

        ItemDto result = itemService.getItemById(itemId);

        assertNull(result);
        verify(itemRepository).findById(itemId);
        verify(itemMapper, never()).toItemDto(any());
    }
}
*/
