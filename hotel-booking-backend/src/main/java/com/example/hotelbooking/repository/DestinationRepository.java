package com.example.hotelbooking.repository;

import com.example.hotelbooking.entity.Destination;
import com.example.hotelbooking.entity.DestinationCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DestinationRepository extends JpaRepository<Destination, Long> {

    List<Destination> findByCategoryAndActiveTrueOrderBySortOrderAsc(DestinationCategory category);

    List<Destination> findByActiveTrueOrderByCategoryAscSortOrderAsc();

    boolean existsByCitySearchNameIgnoreCase(String citySearchName);
}
