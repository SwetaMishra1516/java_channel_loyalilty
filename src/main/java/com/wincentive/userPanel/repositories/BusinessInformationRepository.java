package com.wincentive.userPanel.repositories;

import com.wincentive.userPanel.models.BusinessInformation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BusinessInformationRepository extends JpaRepository<BusinessInformation, Integer> {
    // Custom query methods if needed
}
