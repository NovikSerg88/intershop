package com.novik.intershop.service;

import com.novik.intershop.dto.ItemDto;
import com.novik.intershop.utils.SortType;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;

public interface ItemService {

    List<ItemDto> findAllItemsPagingAndSorting(String search, SortType sort, Integer pageSize, Integer pageNumber);

    Long addItem(String title, String description, MultipartFile img, BigDecimal price);

    ItemDto getItemById(Long itemId);

    List<ItemDto> findAllItemsById(List<Long> itemIds);
}
