package com.ghanshyam.receptionist.business;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/businesses")
public class BusinessController {

    private final BusinessService service;

    public BusinessController(BusinessService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)   // return 201 instead of 200
    public Business create(@Valid @RequestBody CreateBusinessRequest request) {
        return service.create(request);
    }

    @GetMapping
    public List<Business> list() {
        return service.findAll();
    }
}