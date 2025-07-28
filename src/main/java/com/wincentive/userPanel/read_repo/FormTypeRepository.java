package com.wincentive.userPanel.read_repo;

import com.wincentive.userPanel.models.DynamicFormType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface FormTypeRepository extends JpaRepository<DynamicFormType, Long> {
    List<DynamicFormType> findByUserType(String userType);
}
