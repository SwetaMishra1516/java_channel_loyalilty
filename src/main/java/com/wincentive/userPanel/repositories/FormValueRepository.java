package com.wincentive.userPanel.repositories;

import com.wincentive.userPanel.models.DynamicFormValue;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FormValueRepository extends JpaRepository<DynamicFormValue, Long> {
    // Custom query methods can be added here
}
