package com.wincentive.userPanel.repositories;

import com.wincentive.userPanel.models.PageInstruction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface PageInstructionRepository extends JpaRepository<PageInstruction, Long> {
    List<PageInstruction> findByUserType(String userType);
}
