package com.ghanshyam.receptionist.catalog;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.ghanshyam.receptionist.business.Business;
import com.ghanshyam.receptionist.business.BusinessRepository;

@Service
public class CatalogService {

    private final ServiceItemRepository serviceItems;
    private final BusinessRepository businesses;

    public CatalogService(ServiceItemRepository serviceItems, BusinessRepository businesses) {
        this.serviceItems = serviceItems;
        this.businesses = businesses;
    }

    @Transactional
    public ServiceItemResponse create(UUID businessId, CreateServiceItemRequest req) {
        Business business = businesses.findById(businessId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Business not found"));

        ServiceItem item = new ServiceItem(business, req.name(), req.nameHi(), req.durationMin(), req.priceInr());
        return ServiceItemResponse.from(serviceItems.save(item));
    }

    @Transactional(readOnly = true)
    public List<ServiceItemResponse> list(UUID businessId) {
        if (!businesses.existsById(businessId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Business not found");
        }
        return serviceItems.findByBusinessIdAndActiveTrueOrderByNameAsc(businessId)
                .stream()
                .map(ServiceItemResponse::from)
                .toList();
    }
}