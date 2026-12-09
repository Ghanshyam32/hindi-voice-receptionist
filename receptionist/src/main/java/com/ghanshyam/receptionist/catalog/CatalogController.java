package com.ghanshyam.receptionist.catalog;

import java.util.List;
import java.util.UUID;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/businesses/{businessId}/services")
public class CatalogController {

    private final CatalogService catalog;

    public CatalogController(CatalogService catalog) {
        this.catalog = catalog;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ServiceItemResponse create(@PathVariable UUID businessId,
                                      @Valid @RequestBody CreateServiceItemRequest request) {
        return catalog.create(businessId, request);
    }

    @GetMapping
    public List<ServiceItemResponse> list(@PathVariable UUID businessId) {
        return catalog.list(businessId);
    }
}