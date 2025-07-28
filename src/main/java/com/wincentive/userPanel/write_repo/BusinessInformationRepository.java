package com.wincentive.userPanel.write_repo;

import com.wincentive.userPanel.models.BusinessInformation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BusinessInformationRepository extends JpaRepository<BusinessInformation, Integer> {

}
