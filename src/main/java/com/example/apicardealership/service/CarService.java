package com.example.apicardealership.service;

import com.example.apicardealership.dto.BrandSummary;
import com.example.apicardealership.dto.CarRequest;
import com.example.apicardealership.dto.CarResponse;
import com.example.apicardealership.entity.Brand;
import com.example.apicardealership.entity.Car;
import com.example.apicardealership.entity.CarStatus;
import com.example.apicardealership.entity.FuelType;
import com.example.apicardealership.entity.TransmissionType;
import com.example.apicardealership.exception.DuplicateResourceException;
import com.example.apicardealership.exception.ResourceNotFoundException;
import com.example.apicardealership.repository.CarRepository;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class CarService {

    private final CarRepository carRepository;
    private final BrandService brandService;

    public CarService(CarRepository carRepository, BrandService brandService) {
        this.carRepository = carRepository;
        this.brandService = brandService;
    }

    public List<CarResponse> findAll(
            Long brandId,
            CarStatus status,
            FuelType fuelType,
            TransmissionType transmission,
            Integer year,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            String model
    ) {
        Specification<Car> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (brandId != null) {
                predicates.add(cb.equal(root.get("brand").get("id"), brandId));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (fuelType != null) {
                predicates.add(cb.equal(root.get("fuelType"), fuelType));
            }
            if (transmission != null) {
                predicates.add(cb.equal(root.get("transmission"), transmission));
            }
            if (year != null) {
                predicates.add(cb.equal(root.get("year"), year));
            }
            if (minPrice != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("price"), minPrice));
            }
            if (maxPrice != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("price"), maxPrice));
            }
            if (model != null && !model.isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("model")), "%" + model.trim().toLowerCase() + "%"));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };

        Sort sort = Sort.by(Sort.Direction.DESC, "createdAt").and(Sort.by(Sort.Direction.ASC, "id"));
        return carRepository.findAll(spec, sort).stream()
                .map(this::toResponse)
                .toList();
    }

    public List<CarResponse> findByBrandId(Long brandId) {
        brandService.getBrandOrThrow(brandId);
        return carRepository.findByBrandIdOrderByYearDescModelAsc(brandId).stream()
                .map(this::toResponse)
                .toList();
    }

    public CarResponse findById(Long id) {
        return toResponse(getCarOrThrow(id));
    }

    @Transactional
    public CarResponse create(CarRequest request) {
        String normalizedVin = request.vin().trim().toUpperCase();
        if (carRepository.existsByVinIgnoreCase(normalizedVin)) {
            throw new DuplicateResourceException("Ya existe un carro registrado con el VIN '" + normalizedVin + "'");
        }

        Brand brand = brandService.getBrandOrThrow(request.brandId());

        Car car = new Car();
        applyRequest(car, request, normalizedVin, brand);
        Car saved = carRepository.save(car);
        return toResponse(saved);
    }

    @Transactional
    public CarResponse update(Long id, CarRequest request) {
        Car car = getCarOrThrow(id);
        String normalizedVin = request.vin().trim().toUpperCase();
        if (carRepository.existsByVinIgnoreCaseAndIdNot(normalizedVin, id)) {
            throw new DuplicateResourceException("Ya existe otro carro registrado con el VIN '" + normalizedVin + "'");
        }

        Brand brand = brandService.getBrandOrThrow(request.brandId());
        applyRequest(car, request, normalizedVin, brand);
        Car updated = carRepository.save(car);
        return toResponse(updated);
    }

    @Transactional
    public CarResponse updateStatus(Long id, CarStatus status) {
        Car car = getCarOrThrow(id);
        car.setStatus(status);
        Car updated = carRepository.save(car);
        return toResponse(updated);
    }

    @Transactional
    public void delete(Long id) {
        Car car = getCarOrThrow(id);
        carRepository.delete(car);
    }

    private Car getCarOrThrow(Long id) {
        return carRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Carro no encontrado con id: " + id));
    }

    private void applyRequest(Car car, CarRequest request, String normalizedVin, Brand brand) {
        car.setModel(request.model().trim());
        car.setYear(request.year());
        car.setColor(request.color().trim());
        car.setVin(normalizedVin);
        car.setPrice(request.price());
        car.setMileage(request.mileage());
        car.setFuelType(request.fuelType());
        car.setTransmission(request.transmission());
        car.setStatus(request.status() != null ? request.status() : CarStatus.AVAILABLE);
        car.setBrand(brand);
    }

    private CarResponse toResponse(Car car) {
        Brand brand = car.getBrand();
        return new CarResponse(
                car.getId(),
                car.getModel(),
                car.getYear(),
                car.getColor(),
                car.getVin(),
                car.getPrice(),
                car.getMileage(),
                car.getFuelType(),
                car.getTransmission(),
                car.getStatus(),
                new BrandSummary(brand.getId(), brand.getName(), brand.getCountry()),
                car.getCreatedAt(),
                car.getUpdatedAt()
        );
    }
}
