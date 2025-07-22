package com.wincentive.userPanel.repositories;

import com.wincentive.userPanel.models.FormValue;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FormValueRepository extends JpaRepository<FormValue, Long> {
    // Custom query methods can be added here
}
