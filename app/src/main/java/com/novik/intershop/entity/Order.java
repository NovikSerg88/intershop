package com.novik.intershop.entity;

import com.novik.intershop.utils.Status;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;

import java.time.LocalDateTime;

@Table(name = "orders")
@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Order {

    @Id
    private Long id;

    @NonNull
    private Status status = Status.CURRENT;

    @NonNull
    private LocalDateTime created = LocalDateTime.now();

    private LocalDateTime modified;
}
