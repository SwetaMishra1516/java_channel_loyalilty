package com.wincentive.userPanel.services;

import com.wincentive.userPanel.repositories.UsersDataRepository;
import com.wincentive.userPanel.responseDTO.DealerSearchResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class UserService {
    @Autowired
    private UsersDataRepository userDataRespository;
    public List<DealerSearchResponse> searchDealerUnified(String searchText) {
        return userDataRespository.searchDealers(searchText);
    }
}