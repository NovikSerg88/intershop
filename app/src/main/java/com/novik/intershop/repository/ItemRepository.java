package com.novik.intershop.repository;

import com.novik.intershop.entity.Item;
import org.springframework.data.domain.Pageable;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.data.repository.query.Param;
import reactor.core.publisher.Flux;

import java.util.List;


public interface ItemRepository extends R2dbcRepository<Item, Long> {

    @Query("""
            SELECT * FROM items
            WHERE (:search IS NULL OR title ILIKE '%' || :search || '%' OR description ILIKE '%' || :search || '%')
            ORDER BY :sortColumn
            LIMIT :pageSize OFFSET :offset
            """)
    Flux<Item> searchAllPagingAndSorting(@Param("search") String search, @Param("sortColumn") String sortColumn, @Param("pageSize") Integer pageSize, @Param("offset") Integer offset);

    Flux<Item> findAllByIdIn(List<Long> itemIds);
}
