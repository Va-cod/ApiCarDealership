package com.example.apicardealership.controller;

import com.example.apicardealership.dto.BrandRequest;
import com.example.apicardealership.dto.BrandResponse;
import com.example.apicardealership.dto.CarResponse;
import com.example.apicardealership.service.BrandService;
import com.example.apicardealership.service.CarService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/brands")
public class BrandController {

    private final BrandService brandService;
    private final CarService carService;

    public BrandController(BrandService brandService, CarService carService) {
        this.brandService = brandService;
        this.carService = carService;
    }

    @GetMapping
    public ResponseEntity<List<BrandResponse>> findAll(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String country
    ) {
        return ResponseEntity.ok(brandService.findAll(name, country));
    }

    @GetMapping("/{id}")
    public ResponseEntity<BrandResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(brandService.findById(id));
    }

    @GetMapping("/{id}/cars")
    public ResponseEntity<List<CarResponse>> findCarsByBrand(@PathVariable Long id) {
        return ResponseEntity.ok(carService.findByBrandId(id));
    }

    @PostMapping
    public ResponseEntity<BrandResponse> create(@Valid @RequestBody BrandRequest request) {
        BrandResponse created = brandService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<BrandResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody BrandRequest request
    ) {
        return ResponseEntity.ok(brandService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        brandService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
