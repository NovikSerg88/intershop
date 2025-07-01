package com.novik.intershop.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.*;

import java.math.BigDecimal;

@Table(name = "items")
@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Item {

    @Id
    private Long id;

    private String title;

    private String description;

    @Column(name = "img_path")
    private String imgPath;

    private BigDecimal price;
}
