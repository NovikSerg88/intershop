package com.novik.intershop.dto;

import com.novik.intershop.entity.Item;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class ItemDto {
    public Long id;
    public String title;
    public String description;
    public String imgPath;
    public int count;
    public BigDecimal price;
}
