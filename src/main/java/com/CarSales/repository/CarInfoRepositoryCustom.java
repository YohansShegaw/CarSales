package com.CarSales.repository;

import com.CarSales.dto.CarInfoRequest;
import com.CarSales.entity.CarInfo;

import java.util.List;

public interface CarInfoRepositoryCustom {
    List<CarInfo> dynamicSearch(CarInfoRequest request);
}
