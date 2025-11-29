package com.CarSales.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "car_info", indexes = {
        @Index(name = "idx_brand", columnList = "brand"),
        @Index(name = "idx_model", columnList = "model"),
        @Index(name = "idx_location", columnList = "location"),
        @Index(name = "idx_fuel", columnList = "fuel"),
        @Index(name = "idx_transmission", columnList = "transmission"),
        @Index(name = "idx_year", columnList = "year"),
        @Index(name = "idx_price_number", columnList = "priceNumber")
})
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CarInfo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String source;
    private String listingUrl;
    private String title;

    // price stored as string for display, but clean numeric price for search
    private String price;

    @Column(name = "price_number")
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

    @Column(columnDefinition = "TEXT")
    private String description;

    private String imageUrl;
    private String phone;

    private LocalDateTime createdAt;
    private LocalDateTime postedDate;
}
