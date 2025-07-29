package com.wincentive.user_panel.services;

import com.wincentive.user_panel.read_repo.PageInstructionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PageInstructionService {

    private final PageInstructionRepository pageInstructionRepository;

    public String getMainInstructionByUserTypeAndStatus(String userType, Integer status) {
        return pageInstructionRepository.findMainPageInstructionsByUserTypeAndStatus(userType, status);
    }
}
