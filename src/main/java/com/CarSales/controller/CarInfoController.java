package com.CarSales.controller;

import com.CarSales.dto.CarInfoRequest;
import com.CarSales.dto.CarInfoResponseDto;
import com.CarSales.service.CarInfoService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cars")
public class CarInfoController {

    private final CarInfoService carInfoService;

    public CarInfoController(CarInfoService carInfoService) {
        this.carInfoService = carInfoService;
    }

    @GetMapping
    public ResponseEntity<List<CarInfoResponseDto>> getAllCars() {
        return ResponseEntity.ok(carInfoService.getAllCars());
    }

    @PostMapping("/search")
    public ResponseEntity<List<CarInfoResponseDto>> searchCars(
            @RequestBody CarInfoRequest request
    ) {
        return ResponseEntity.ok(carInfoService.searchCars(request));
    }

}

