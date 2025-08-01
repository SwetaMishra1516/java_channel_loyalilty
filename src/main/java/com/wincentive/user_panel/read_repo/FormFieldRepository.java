package com.wincentive.user_panel.read_repo;

import com.wincentive.user_panel.models.DynamicFormField;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface FormFieldRepository extends JpaRepository<DynamicFormField, Long> {
//    List<DynamicFormField> findByTypeId(Integer typeId);
    List<DynamicFormField> findByTypeIdAndStatus(Integer typeId, Integer status);
}
