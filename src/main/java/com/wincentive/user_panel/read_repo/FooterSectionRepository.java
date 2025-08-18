package com.wincentive.user_panel.read_repo;

import com.wincentive.user_panel.models.FooterSection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface FooterSectionRepository extends JpaRepository<FooterSection, Long> {
    @Query("""
        SELECT DISTINCT fs
        FROM FooterSection fs
        LEFT JOIN FETCH fs.items fi
        WHERE fs.status = :status AND (fi.status = 1 OR fi.status IS NULL)
        ORDER BY fs.displayOrder ASC, fi.displayOrder ASC
    """)
    List<FooterSection> findActiveSectionsWithItems(@Param("status") Integer status);
}
