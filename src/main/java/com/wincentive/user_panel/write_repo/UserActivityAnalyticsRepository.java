package com.wincentive.user_panel.write_repo;

import com.wincentive.user_panel.models.UserActivityAnalytics;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserActivityAnalyticsRepository extends JpaRepository<UserActivityAnalytics, Long> {

}