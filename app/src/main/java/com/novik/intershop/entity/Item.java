package com.novik.intershop.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.*;

import java.math.BigDecimal;

@Table(name = "items")
@Entity
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id")
public class Item {

    @Id
    private Long id;

    @NonNull
    private String title;

    @NonNull
    private String description;

    @Column(name = "img_path")
    private String imgPath;

    @NonNull
    private BigDecimal price;
}
