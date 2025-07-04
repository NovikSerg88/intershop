package com.novik.intershop.dto;

import com.novik.intershop.entity.Item;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@AllArgsConstructor
@NoArgsConstructor
@Getter
public class ItemDto {
    public Long id;
    public String title;
    public String description;
    public String imgPath;
    public int count;
    public BigDecimal price;

    public ItemDto(Item item, int count) {
        this.id = item.getId();
        this.title = item.getTitle();
        this.description = item.getDescription();
        this.imgPath = item.getImgPath();
        this.price = item.getPrice();
        this.count = count;
    }
}
