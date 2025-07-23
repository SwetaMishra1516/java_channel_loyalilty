package com.wincentive.userPanel.repositories;

import com.wincentive.userPanel.models.PageInstruction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface PageInstructionRepository extends JpaRepository<PageInstruction, Long> {
    @Query("SELECT p.mainPageInstructions FROM PageInstruction p WHERE p.userType = :userType AND p.status = :status")
    String findMainPageInstructionsByUserTypeAndStatus(@Param("userType") String userType, @Param("status") Integer status);

}
