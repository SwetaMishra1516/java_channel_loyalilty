package com.wincentive.user_panel.services;

import com.wincentive.user_panel.write_repo.UsersDataRepository;
import com.wincentive.user_panel.response_dto.DealerSearchResponse;
import jakarta.persistence.Cacheable;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Cacheable
@Service
@RequiredArgsConstructor
public class UserService {
    private final UsersDataRepository userDataRepository;

    public List<DealerSearchResponse> searchDealerUnified(String searchText) {
        return userDataRepository.searchDealers(searchText);
    }

    public String getUserStatusByPhoneNumber(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.isEmpty()) {
            return "INVALID_NUMBER";
        }

        return userDataRepository.findByMobileNumber(phoneNumber)
                .map(user -> user.getStatus() != null ? user.getStatus().toString() : "NO_DATA_FOUND").orElse("NO_DATA_FOUND");

    }
}

//30594+39400+3760= 73754-30933