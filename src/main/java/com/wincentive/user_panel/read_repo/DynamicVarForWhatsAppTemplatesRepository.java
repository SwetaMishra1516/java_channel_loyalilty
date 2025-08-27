package com.wincentive.user_panel.read_repo;

import com.wincentive.user_panel.models.DynamicVarForWhatsAppTemplates;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface DynamicVarForWhatsAppTemplatesRepository extends JpaRepository<DynamicVarForWhatsAppTemplates, Long> {
    List<DynamicVarForWhatsAppTemplates> findByTemplateIdOrderByVarIndexAsc(Long templateId);
}