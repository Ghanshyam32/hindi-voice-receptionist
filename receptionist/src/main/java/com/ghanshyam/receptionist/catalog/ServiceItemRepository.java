package com.ghanshyam.receptionist.catalog;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ServiceItemRepository extends JpaRepository<ServiceItem, UUID> {

    List<ServiceItem> findByBusinessIdAndActiveTrueOrderByNameAsc(UUID businessId);
}