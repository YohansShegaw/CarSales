package com.CarSales.service;

import com.CarSales.dto.CarInfoRequest;
import com.CarSales.dto.CarInfoResponseDto;
import com.CarSales.entity.CarInfo;
import com.CarSales.repository.CarInfoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CarInfoService {

    @Autowired
    private CarInfoRepository carInfoRepository;

    public List<CarInfoResponseDto> getAllCars() {
        return carInfoRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    public List<CarInfoResponseDto> searchCars(CarInfoRequest request) {
        return carInfoRepository.dynamicSearch(request).stream().map(this::mapToDto).collect(Collectors.toList());
    }

    private CarInfoResponseDto mapToDto(CarInfo carInfo) {
        return CarInfoResponseDto.builder()
                .id(carInfo.getId())
                .source(carInfo.getSource())
                .listingUrl(carInfo.getListingUrl())
                .title(carInfo.getTitle())
                .price(carInfo.getPrice())
                .priceNumber(carInfo.getPriceNumber())
                .brand(carInfo.getBrand())
                .model(carInfo.getModel())
                .year(carInfo.getYear())
                .fuel(carInfo.getFuel())
                .transmission(carInfo.getTransmission())
                .bodyType(carInfo.getBodyType())
                .mileage(carInfo.getMileage())
                .engineSize(carInfo.getEngineSize())
                .color(carInfo.getColor())
                .location(carInfo.getLocation())
                .description(carInfo.getDescription())
                .imageUrl(carInfo.getImageUrl())
                .phone(carInfo.getPhone())
                .createdAt(carInfo.getCreatedAt() != null ? carInfo.getCreatedAt().toString() : null)
                .postedDate(carInfo.getPostedDate() != null ? carInfo.getPostedDate().toString() : null)
                .build();
    }

}