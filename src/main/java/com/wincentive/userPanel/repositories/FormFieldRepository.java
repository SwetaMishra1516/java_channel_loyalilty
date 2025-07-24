package com.wincentive.userPanel.repositories;

import com.wincentive.userPanel.models.DynamicFormField;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FormFieldRepository extends JpaRepository<DynamicFormField, Long> {
    List<DynamicFormField> findByTypeId(Integer typeId);
}
