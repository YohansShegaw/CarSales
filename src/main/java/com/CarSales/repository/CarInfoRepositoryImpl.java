package com.CarSales.repository;

import com.CarSales.dto.CarInfoRequest;
import com.CarSales.entity.CarInfo;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

@Repository
public class CarInfoRepositoryImpl implements CarInfoRepositoryCustom {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public List<CarInfo> dynamicSearch(CarInfoRequest request) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<CarInfo> cq = cb.createQuery(CarInfo.class);
        Root<CarInfo> root = cq.from(CarInfo.class);

        List<Predicate> predicates = new ArrayList<>();

        if (request.getBrand() != null && !request.getBrand().isEmpty()) {
            predicates.add(cb.equal(cb.lower(root.get("brand")), request.getBrand().toLowerCase()));
        }
        if (request.getModel() != null && !request.getModel().isEmpty()) {
            predicates.add(cb.equal(cb.lower(root.get("model")), request.getModel().toLowerCase()));
        }
        if (request.getLocation() != null && !request.getLocation().isEmpty()) {
            predicates.add(cb.equal(cb.lower(root.get("location")), request.getLocation().toLowerCase()));
        }
        if (request.getFuel() != null && !request.getFuel().isEmpty()) {
            predicates.add(cb.equal(cb.lower(root.get("fuel")), request.getFuel().toLowerCase()));
        }
        if (request.getTransmission() != null && !request.getTransmission().isEmpty()) {
            predicates.add(cb.equal(cb.lower(root.get("transmission")), request.getTransmission().toLowerCase()));
        }

        // Year filtering
        if (request.getYearOp() != null && request.getYear() != null) {
            switch (request.getYearOp()) {
                case "eq" -> predicates.add(cb.equal(root.get("year"), request.getYear()));
                case "gt" -> predicates.add(cb.greaterThan(root.get("year"), request.getYear()));
                case "ge" -> predicates.add(cb.greaterThanOrEqualTo(root.get("year"), request.getYear()));
                case "lt" -> predicates.add(cb.lessThan(root.get("year"), request.getYear()));
                case "le" -> predicates.add(cb.lessThanOrEqualTo(root.get("year"), request.getYear()));
                case "between" -> {
                    if (request.getYearTo() != null) {
                        predicates.add(cb.between(root.get("year"), request.getYear(), request.getYearTo()));
                    }
                }
            }
        }

        if (request.getPriceMin() != null) {
            predicates.add(cb.greaterThanOrEqualTo(root.get("priceNumber"), request.getPriceMin()));
        }
        if (request.getPriceMax() != null) {
            predicates.add(cb.lessThanOrEqualTo(root.get("priceNumber"), request.getPriceMax()));
        }

        cq.where(predicates.toArray(new Predicate[0]));

        return entityManager.createQuery(cq).getResultList();
    }
}
