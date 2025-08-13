package com.wincentive.user_panel.read_repo;

import com.wincentive.user_panel.models.DynamicFormType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface FormTypeRepository extends JpaRepository<DynamicFormType, Long> {
    List<DynamicFormType> findByUserTypeAndStatus(String userType , Integer status);
    @Query("""
        SELECT DISTINCT t FROM DynamicFormType t
        LEFT JOIN FETCH t.fields f
        WHERE t.userType = :userType 
          AND t.status = :status
          AND (f.status = :status OR f IS NULL)
    """)
    List<DynamicFormType> findWithFieldsByUserTypeAndStatus(
            @Param("userType") String userType,
            @Param("status") Integer status
    );
}
