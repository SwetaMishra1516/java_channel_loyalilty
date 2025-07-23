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

    public String generateAndSaveOtp(UserOtpRequest request) {
        // OTP generate (6-digit)
        int otpInt = new Random().nextInt(900000) + 100000;
        String otp = String.valueOf(otpInt);

        System.out.println("OTP for mobile " + request.getMobileNumber() + " is: " + otp);

        // Save in DB
        UserOtp userOtp = UserOtp.builder()
                .userId(Long.valueOf(request.getUserId()))
                .adminId(Integer.valueOf(request.getAdminId()))
                .otp(Integer.parseInt(otp))
                .status(1)
                .createdDate(LocalDateTime.now())
                .createdBy(request.getClientId())
                .description("OTP sent to user")
                .expiryDate(LocalDateTime.now().plusMinutes(5))
                .resend(0)
                .mobileNumber(request.getMobileNumber())
                .build();

        userOtpRepository.save(userOtp);

        return otp;
    }

}
