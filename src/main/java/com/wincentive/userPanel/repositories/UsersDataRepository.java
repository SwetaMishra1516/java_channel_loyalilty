package com.wincentive.userPanel.repositories;

import com.wincentive.userPanel.models.UsersData;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UsersDataRepository extends JpaRepository<UsersData, Long> {
    // Custom query methods if needed
}