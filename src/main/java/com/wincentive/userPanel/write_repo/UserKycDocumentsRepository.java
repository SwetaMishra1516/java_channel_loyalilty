package com.wincentive.userPanel.write_repo;

import com.wincentive.userPanel.models.UserKycDocuments;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserKycDocumentsRepository extends JpaRepository<UserKycDocuments, Integer> {

}
