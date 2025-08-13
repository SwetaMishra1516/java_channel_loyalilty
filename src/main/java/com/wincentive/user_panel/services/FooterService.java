package com.wincentive.user_panel.services;

import com.wincentive.user_panel.utilities.Exceptions;
import com.wincentive.user_panel.constants.AppConstants;
import com.wincentive.user_panel.models.FooterSection;
import com.wincentive.user_panel.read_repo.FooterSectionRepository;
import com.wincentive.user_panel.response_dto.FooterItemResponse;
import com.wincentive.user_panel.response_dto.FooterSectionResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FooterService {

    private final FooterSectionRepository footerSectionRepository;

    public List<FooterSectionResponseDTO> getActiveFooter() {
        try {
            List<FooterSection> activeSections = footerSectionRepository.findByStatus(AppConstants.ACTIVE_STATUS);
            return activeSections.stream().map(section -> {
                FooterSectionResponseDTO sectionDTO = new FooterSectionResponseDTO();
                sectionDTO.setSectionName(section.getSectionName());
                sectionDTO.setDisplayOrder(section.getDisplayOrder());

                List<FooterItemResponse> itemDTOs = section.getItems().stream()
                        .filter(item -> item.getStatus() != null && item.getStatus() == 1)
                        .map(item -> {
                            FooterItemResponse itemDTO = new FooterItemResponse();
                            itemDTO.setItemLabel(item.getItemLabel());
                            itemDTO.setItemType(item.getItemType());
                            itemDTO.setItemValue(item.getItemValue());
                            itemDTO.setDisplayOrder(item.getDisplayOrder());
                            return itemDTO;
                        })
                        .toList();
                sectionDTO.setItems(itemDTOs);
                return sectionDTO;
            }).toList();
        } catch (Exception e) {
            throw new Exceptions.FooterFetchException("Error while fetching footer data", e);
        }
    }

}