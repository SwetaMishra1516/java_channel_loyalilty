package com.wincentive.userPanel.services;

import com.wincentive.userPanel.models.PageInstruction;
import com.wincentive.userPanel.repositories.PageInstructionRepository;
import com.wincentive.userPanel.responseDTO.PageInstructionResponseDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class PageInstructionService {

    @Autowired
    private PageInstructionRepository pageInstructionRepository;

    public List<PageInstructionResponseDTO> getInstructionsByUserType(String userType) {
        List<PageInstruction> instructions = pageInstructionRepository.findByUserType(userType);

        // Convert entity list to DTO list
        return instructions.stream()
                .map(instruction -> new PageInstructionResponseDTO(
                        instruction.getMainPageInstructions(),
                        instruction.getUserType()))
                .toList();
    }
}
