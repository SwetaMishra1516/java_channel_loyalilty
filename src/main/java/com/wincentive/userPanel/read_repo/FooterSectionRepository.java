package com.wincentive.userPanel.read_repo;

import com.wincentive.userPanel.models.FooterSection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface FooterSectionRepository extends JpaRepository<FooterSection, Long> {
    List<FooterSection> findByStatus(Integer status); // status = 1 (active)
}
