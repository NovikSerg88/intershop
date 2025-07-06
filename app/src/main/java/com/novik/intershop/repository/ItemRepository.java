package com.novik.intershop.repository;

import com.novik.intershop.dto.ItemDto;
import com.novik.intershop.entity.Item;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;


public interface ItemRepository extends JpaRepository<Item, Long> {

    @Query("""
            SELECT item
            FROM Item item
            WHERE :search IS NULL
            OR item.title ILIKE %:search%
            OR item.description ILIKE %:search%
            """)
    Page<Item> searchAllPagingAndSorting(@Param("search") String search, Pageable pageable);

    @Modifying(clearAutomatically = true)
    @Query("""
            UPDATE Item item
            SET item.imgPath = :imgPath
            WHERE item.id = :itemId
            """)
    void updateImagePath(@Param("itemId") Long itemId, @Param("imgPath") String imgPath);

    List<Item> findAllByIdIn(List<Long> itemId);
}
