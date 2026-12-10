package com.ghanshyam.receptionist.schedule;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface WorkingHoursRepository extends JpaRepository<WorkingHours, UUID> {

    List<WorkingHours> findByBusinessIdOrderByDayOfWeekAscOpenTimeAsc(UUID businessId);

    void deleteByBusinessId(UUID businessId);

    List<WorkingHours> findByBusinessIdAndDayOfWeekOrderByOpenTimeAsc(UUID businessId, int dayOfWeek);
}