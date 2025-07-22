package com.wincentive.userPanel.repositories;

import com.wincentive.userPanel.models.FormField;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FormFieldRepository extends JpaRepository<FormField, Long> {
    // Custom query methods can be added here
}
