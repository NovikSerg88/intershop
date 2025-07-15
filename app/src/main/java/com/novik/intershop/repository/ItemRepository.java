package com.novik.intershop.repository;

import com.novik.intershop.entity.Item;
import org.springframework.data.domain.Pageable;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.data.repository.query.Param;
import reactor.core.publisher.Flux;


public interface ItemRepository extends R2dbcRepository<Item, Long> {

    @Query("""
            SELECT * FROM items
            WHERE :search IS NULL
            OR title ILIKE CONCAT('%', :search, '%')
            OR description ILIKE CONCAT('%', :search, '%')
            ORDER BY 
            CASE WHEN :#{#pageable.sort.sorted} THEN 
                CASE 
                    WHEN :#{#pageable.sort.orderFor('title')} IS NOT NULL THEN title
                    WHEN :#{#pageable.sort.orderFor('price')} IS NOT NULL THEN price::text
                END
            END
            LIMIT :#{#pageable.pageSize} OFFSET :#{#pageable.offset}
            """)
    Flux<Item> searchAllPagingAndSorting(@Param("search") String search,
                                         @Param("pageable") Pageable pageable);
}
