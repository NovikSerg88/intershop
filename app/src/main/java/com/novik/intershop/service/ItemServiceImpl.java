package com.novik.intershop.service;

import com.novik.intershop.dto.ItemDto;
import com.novik.intershop.entity.Item;
import com.novik.intershop.mapper.ItemMapper;
import com.novik.intershop.repository.ItemRepository;
import com.novik.intershop.utils.SortType;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

import static org.apache.commons.io.FilenameUtils.getExtension;

@Service
@RequiredArgsConstructor
public class ItemServiceImpl implements ItemService {

    private final ItemRepository itemRepository;
    private final ItemMapper itemMapper;


    @Override
    public List<ItemDto> findAllItemsPagingAndSorting(String search, SortType sort, Integer pageSize, Integer pageNumber) {
        Pageable page = resolvePageable(sort, pageSize, pageNumber - 1);
        Page<Item> items = itemRepository.searchAllPagingAndSorting(search, page);

        return items.getContent()
                .stream()
                .map(itemMapper::toItemDto)
                .toList();
    }

    @Override
    public Long addItem(String title, String description, MultipartFile img, BigDecimal price) {

        Item item = Item.builder()
                .title(title)
                .description(description)
                .price(price)
                .build();

        itemRepository.save(item);
        Long itemId = item.getId();

        if (img.isEmpty()) {
            return itemId;
        }
        try {
            String imgPath = uploadImage(itemId, img);
            itemRepository.updateImagePath(itemId, imgPath);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return itemId;
    }

    @Override
    public ItemDto getItemById(Long itemId) {
        return itemRepository.findById(itemId)
                .map(itemMapper::toItemDto)
                .orElse(null);
    }

    @Override
    public List<ItemDto> findAllItemsById(List<Long> itemIds) {
        return itemRepository.findAllByIdIn(itemIds)
                .stream()
                .map(itemMapper::toItemDto)
                .toList();
    }

    private Pageable resolvePageable(SortType sortType, Integer pageSize, Integer pageNumber) {
        return switch (sortType) {
            case NO -> PageRequest.of(pageNumber, pageSize);
            case ALPHA -> PageRequest.of(pageNumber, pageSize, Sort.by(Sort.Direction.ASC, "title"));
            case PRICE -> PageRequest.of(pageNumber, pageSize, Sort.by(Sort.Direction.ASC, "price"));
        };
    }

    private String uploadImage(Long itemId, MultipartFile image) throws IOException {

        String imagePath = "item-image-" + itemId + "." + getExtension(image.getOriginalFilename());

        Path uploadDir = Paths.get(System.getProperty("user.dir"), "uploads/images");
        Files.createDirectories(uploadDir);

        Path path = uploadDir.resolve(imagePath);
        image.transferTo(path);

        return imagePath;
    }
}
