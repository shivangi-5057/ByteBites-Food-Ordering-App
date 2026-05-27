package com.food.restaurant.dto;

import java.io.Serializable;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RestaurantResponseDTO implements Serializable {
	
	private static final long serialVersionUID = 1L;

    private Long id;
    private String name;
    private String description;
    private String address;
    private String city;
    private Double rating;
    private Boolean isOpen;
}