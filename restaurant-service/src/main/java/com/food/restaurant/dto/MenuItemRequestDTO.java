package com.food.restaurant.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MenuItemRequestDTO {

    private Long restaurantId;
    private Long categoryId;
    private String name;
    private String description;
    private Double price;
}
