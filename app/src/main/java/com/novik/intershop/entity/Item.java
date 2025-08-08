package com.novik.intershop.entity;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.math.BigDecimal;

@Table("items")
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@RequiredArgsConstructor
public class Item {

    @Id
    private Long id;

    @NonNull
    private String title;

    @NonNull
    private String description;

    @Column("img_path")
    private String imgPath;

    @Column("price")
    private BigDecimal price;

}
