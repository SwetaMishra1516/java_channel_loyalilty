package com.wincentive.user_panel.read_repo;

import com.wincentive.user_panel.models.StateZoneData;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface StateZoneDataRepo extends JpaRepository<StateZoneData, Long> {
    Optional<StateZoneData> findByStateNameIgnoreCase(String stateName);
}
