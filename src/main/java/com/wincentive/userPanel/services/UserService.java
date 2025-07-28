package com.wincentive.userPanel.services;

import com.wincentive.userPanel.read_repo.UsersDataRepository;
import com.wincentive.userPanel.responseDTO.DealerSearchResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UsersDataRepository userDataRepository;

    public List<DealerSearchResponse> searchDealerUnified(String searchText) {
        return userDataRepository.searchDealers(searchText);
    }
}