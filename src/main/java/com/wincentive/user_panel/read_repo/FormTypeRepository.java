package com.wincentive.user_panel.read_repo;

import com.wincentive.user_panel.models.DynamicFormType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface FormTypeRepository extends JpaRepository<DynamicFormType, Long> {
    List<DynamicFormType> findByUserTypeAndStatus(String userType , Integer status);
}
