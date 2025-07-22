package com.wincentive.userPanel.repositories;

import com.wincentive.userPanel.models.FormType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FormTypeRepository extends JpaRepository<FormType, Long> {
    // Custom query methods (if needed) can go here
}
