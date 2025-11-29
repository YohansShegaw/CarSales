package com.CarSales.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CarInfoResponseDto {
    private Long id;
    private String source;
    private String listingUrl;
    private String title;
    private String price;
    private Long priceNumber;
    private String brand;
    private String model;
    private Integer year;
    private String fuel;
    private String transmission;
    private String bodyType;
    private String mileage;
    private String engineSize;
    private String color;
    private String location;
    private String description;
    private String imageUrl;
    private String phone;
    private String createdAt;
    private String postedDate;
}
