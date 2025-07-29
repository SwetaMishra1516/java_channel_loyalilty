package com.wincentive.user_panel.write_repo;

import com.wincentive.user_panel.models.UserOtp;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserOtpRepository extends JpaRepository<UserOtp, Long> {
    UserOtp findTopByMobileNumberOrderByCreatedDateDesc(String mobileNumber);

}
