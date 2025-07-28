package com.wincentive.userPanel.write_repo;

import com.wincentive.userPanel.models.DynamicFormValue;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FormValueRepository extends JpaRepository<DynamicFormValue, Long> {

}
