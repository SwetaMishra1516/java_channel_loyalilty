package com.wincentive.userPanel.repositories;

import com.wincentive.userPanel.models.FormType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FormTypeRepository extends JpaRepository<FormType, Long> {
    List<FormType> findByUserType(String userType);
}
