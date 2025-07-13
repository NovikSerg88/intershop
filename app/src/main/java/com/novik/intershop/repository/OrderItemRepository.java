package com.novik.intershop.repository;

import com.novik.intershop.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {


    <S extends OrderItem> List<S> saveAll(Iterable<S> entities);

}
