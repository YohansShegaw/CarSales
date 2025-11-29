package com.CarSales.dto;

import lombok.Data;

@Data
public class CarInfoRequest {
    private String brand;
    private String model;
    private String location;
    private String fuel;
    private String transmission;
    private String yearOp;       // eq, gt, ge, lt, le, between
    private Integer year;
    private Integer yearTo;
    private Long priceMin;
    private Long priceMax;
}
