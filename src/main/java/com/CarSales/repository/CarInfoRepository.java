package com.CarSales.repository;

import com.CarSales.entity.CarInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CarInfoRepository extends JpaRepository<CarInfo, Long>, CarInfoRepositoryCustom {

//    @Query("SELECT c FROM CarInfo c " +
//            "WHERE (:brand IS NULL OR LOWER(c.brand) = LOWER(:brand)) " +
//            "  AND (:model IS NULL OR LOWER(c.model) = LOWER(:model)) " +
//            "  AND (:location IS NULL OR LOWER(c.location) = LOWER(:location)) " +
//            "  AND (:fuel IS NULL OR LOWER(c.fuel) = LOWER(:fuel)) " +
//            "  AND (:transmission IS NULL OR LOWER(c.transmission) = LOWER(:transmission)) " +
//            "  AND (:year IS NULL OR c.year = :year) " +
//            "  AND (:priceMin IS NULL OR c.priceNumber >= :priceMin) " +
//            "  AND (:priceMax IS NULL OR c.priceNumber <= :priceMax)")
//    List<CarInfo> search(
//            @Param("brand") String brand,
//            @Param("model") String model,
//            @Param("location") String location,
//            @Param("fuel") String fuel,
//            @Param("transmission") String transmission,
//            @Param("year") String year,
//            @Param("priceMin") Long priceMin,
//            @Param("priceMax") Long priceMax
//    );

}
