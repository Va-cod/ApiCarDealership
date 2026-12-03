package com.example.apicardealership.repository;

import com.example.apicardealership.entity.Car;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface CarRepository extends JpaRepository<Car, Long>, JpaSpecificationExecutor<Car> {

    boolean existsByVinIgnoreCase(String vin);

    boolean existsByVinIgnoreCaseAndIdNot(String vin, Long id);

    boolean existsByBrandId(Long brandId);

    long countByBrandId(Long brandId);

    @EntityGraph(attributePaths = "brand")
    List<Car> findByBrandIdOrderByYearDescModelAsc(Long brandId);

    @Override
    @EntityGraph(attributePaths = "brand")
    Optional<Car> findById(Long id);

    @Override
    @EntityGraph(attributePaths = "brand")
    List<Car> findAll(Specification<Car> spec, Sort sort);

    @Query("SELECT c.brand.id, COUNT(c) FROM Car c GROUP BY c.brand.id")
    List<Object[]> countCarsGroupedByBrandId();
}
