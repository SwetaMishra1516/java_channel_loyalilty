package com.wincentive.userPanel.write_repo;

import com.wincentive.userPanel.models.UserLoginAnalytic;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserLoginAnalyticRepository extends JpaRepository<UserLoginAnalytic, Long> {

}
