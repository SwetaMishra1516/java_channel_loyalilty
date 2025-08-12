package com.wincentive.user_panel.write_repo;

import com.wincentive.user_panel.models.DynamicFormValue;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface FormValueRepository extends JpaRepository<DynamicFormValue, Long> {
    List<DynamicFormValue> findByUserAutoId(Long userId);
}
