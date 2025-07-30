package com.wincentive.user_panel.write_repo;

import com.wincentive.user_panel.models.BusinessInformation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BusinessInformationRepository extends JpaRepository<BusinessInformation, Integer> {
    Optional<BusinessInformation> findByUserId(Long userId);
    BusinessInformation findTopByUserId(Long userId);
}
