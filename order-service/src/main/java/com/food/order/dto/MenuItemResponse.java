package com.food.order.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MenuItemResponse {

    private Long id;
    private Long restaurantId;
    private String name;
    private Double price;
    private Boolean isAvailable;
}
