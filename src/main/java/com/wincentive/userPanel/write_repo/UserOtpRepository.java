package com.wincentive.userPanel.write_repo;

import com.wincentive.userPanel.models.UserOtp;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserOtpRepository extends JpaRepository<UserOtp, Long> {
    UserOtp findTopByMobileNumberOrderByCreatedDateDesc(String mobileNumber);

}
