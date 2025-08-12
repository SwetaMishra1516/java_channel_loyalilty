package com.wincentive.user_panel.write_repo;

import com.wincentive.user_panel.models.UserKycDocuments;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface UserKycDocumentsRepository extends JpaRepository<UserKycDocuments, Integer> {
    Optional<UserKycDocuments> findByUserAutoId(Long userId);
}
