package com.wincentive.userPanel.services;

import com.wincentive.userPanel.models.UserOtp;
import com.wincentive.userPanel.repositories.UserOtpRepository;
import com.wincentive.userPanel.requestDTO.UserOtpRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.Random;

@Service
public class OtpService {

    @Autowired
    private UserOtpRepository userOtpRepository;

    public void generateAndSaveOtp(UserOtpRequest request) {
        Integer otp = new Random().nextInt(900000) + 100000;

        System.out.println("OTP for mobile " + request.getMobileNumber() + " is: " + otp);

        UserOtp userOtp = UserOtp.builder()
                .userId((long) request.getUserId())
                .adminId(request.getAdminId())
                .otp(otp)
                .status(1)
                .createdDate(LocalDateTime.now())
                .createdBy(request.getClientId())  // ✅ yeh String hona chahiye
                .description("OTP sent to user")   // ✅ static description
                .expiryDate(LocalDateTime.now().plusMinutes(5))
                .resend(0)
                .mobileNumber(request.getMobileNumber())
                .build();

        userOtpRepository.save(userOtp);
    }
}
