package com.wincentive.user_panel.write_repo;

import com.wincentive.user_panel.models.UserKycDocuments;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserKycDocumentsRepository extends JpaRepository<UserKycDocuments, Integer> {
    UserKycDocuments findTopByUserId(Long userId);
}
