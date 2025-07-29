package com.wincentive.user_panel.read_repo;

import com.wincentive.user_panel.models.FooterSection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface FooterSectionRepository extends JpaRepository<FooterSection, Long> {
    List<FooterSection> findByStatus(Integer status); // status = 1 (active)
}
