package com.ghanshyam.receptionist.business;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BusinessService {

    private final BusinessRepository repository;

    // Spring automatically passes in the repository (this is "dependency injection")
    public BusinessService(BusinessRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public Business create(CreateBusinessRequest request) {
        Business business = new Business(request.name(), request.phone(), request.address());
        return repository.save(business);
    }

    @Transactional(readOnly = true)
    public List<Business> findAll() {
        return repository.findAll();
    }
}