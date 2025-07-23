package com.wincentive.userPanel.services;

import com.wincentive.userPanel.repositories.PageInstructionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class PageInstructionService {

    @Autowired
    private PageInstructionRepository pageInstructionRepository;

    public String getMainInstructionByUserTypeAndStatus(String userType, Integer status) {
        return pageInstructionRepository.findMainPageInstructionsByUserTypeAndStatus(userType, status);
    }

}
