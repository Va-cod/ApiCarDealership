package com.example.apicardealership.service;

import com.example.apicardealership.dto.BrandRequest;
import com.example.apicardealership.dto.BrandResponse;
import com.example.apicardealership.entity.Brand;
import com.example.apicardealership.exception.BusinessConflictException;
import com.example.apicardealership.exception.DuplicateResourceException;
import com.example.apicardealership.exception.ResourceNotFoundException;
import com.example.apicardealership.repository.BrandRepository;
import com.example.apicardealership.repository.CarRepository;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class BrandService {

    private final BrandRepository brandRepository;
    private final CarRepository carRepository;

    public BrandService(BrandRepository brandRepository, CarRepository carRepository) {
        this.brandRepository = brandRepository;
        this.carRepository = carRepository;
    }

    public List<BrandResponse> findAll(String name, String country) {
        Specification<Brand> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (name != null && !name.isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("name")), "%" + name.trim().toLowerCase() + "%"));
            }
            if (country != null && !country.isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("country")), "%" + country.trim().toLowerCase() + "%"));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };

        List<Brand> brands = brandRepository.findAll(spec, Sort.by(Sort.Direction.ASC, "name"));
        Map<Long, Long> carCounts = new HashMap<>();
        for (Object[] row : carRepository.countCarsGroupedByBrandId()) {
            carCounts.put((Long) row[0], (Long) row[1]);
        }

        return brands.stream()
                .map(brand -> toResponse(brand, carCounts.getOrDefault(brand.getId(), 0L)))
                .toList();
    }

    public BrandResponse findById(Long id) {
        Brand brand = getBrandOrThrow(id);
        long carCount = carRepository.countByBrandId(brand.getId());
        return toResponse(brand, carCount);
    }

    @Transactional
    public BrandResponse create(BrandRequest request) {
        String normalizedName = request.name().trim();
        if (brandRepository.existsByNameIgnoreCase(normalizedName)) {
            throw new DuplicateResourceException("Ya existe una marca con el nombre '" + normalizedName + "'");
        }

        Brand brand = new Brand(normalizedName, request.country().trim(), request.foundedYear());
        Brand saved = brandRepository.save(brand);
        return toResponse(saved, 0L);
    }

    @Transactional
    public BrandResponse update(Long id, BrandRequest request) {
        Brand brand = getBrandOrThrow(id);
        String normalizedName = request.name().trim();
        if (brandRepository.existsByNameIgnoreCaseAndIdNot(normalizedName, id)) {
            throw new DuplicateResourceException("Ya existe otra marca con el nombre '" + normalizedName + "'");
        }

        brand.setName(normalizedName);
        brand.setCountry(request.country().trim());
        brand.setFoundedYear(request.foundedYear());

        Brand updated = brandRepository.save(brand);
        long carCount = carRepository.countByBrandId(updated.getId());
        return toResponse(updated, carCount);
    }

    @Transactional
    public void delete(Long id) {
        Brand brand = getBrandOrThrow(id);
        if (carRepository.existsByBrandId(id)) {
            throw new BusinessConflictException(
                    "No se puede eliminar la marca '" + brand.getName() + "' porque tiene carros asociados"
            );
        }
        brandRepository.delete(brand);
    }

    public Brand getBrandOrThrow(Long id) {
        return brandRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Marca no encontrada con id: " + id));
    }

    private BrandResponse toResponse(Brand brand, long carCount) {
        return new BrandResponse(
                brand.getId(),
                brand.getName(),
                brand.getCountry(),
                brand.getFoundedYear(),
                carCount,
                brand.getCreatedAt(),
                brand.getUpdatedAt()
        );
    }
}
