package com.wincentive.userPanel.repositories;

import com.wincentive.userPanel.models.UserData;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserDataRepository extends JpaRepository<UserData, Long> {
    // Add custom finder methods if needed
}
