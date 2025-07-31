package com.wincentive.user_panel.services;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.wincentive.user_panel.constants.AppConstants;
import com.wincentive.user_panel.models.StateZoneData;
import com.wincentive.user_panel.read_repo.StateZoneDataRepo;
import com.wincentive.user_panel.requestDTO.PinCodeRequestDTO;
import com.wincentive.user_panel.responseDTO.BaseApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.util.*;

@Service
@RequiredArgsConstructor
public class PinCodeService {

    private final RestTemplate restTemplate;
    private final StateZoneDataRepo stateZoneDataRepository;

    @Value("${pinCode.api.url}")
    private String pinCodeApiUrl;

    public ResponseEntity<BaseApiResponse> fetchLocationFromPin(String decryptedJson) {
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            PinCodeRequestDTO requestDTO = objectMapper.readValue(decryptedJson, PinCodeRequestDTO.class);
            String pinCode = requestDTO.getPinCode();
            if (pinCode == null || pinCode.isEmpty()) {
                return ResponseEntity.badRequest().body(BaseApiResponse.builder().status(AppConstants.STATUS_ERROR).success(AppConstants.FAILURE).message(AppConstants.MISSING_PIN).data(null).build());
            }
            String url = pinCodeApiUrl + pinCode;
            HttpHeaders headers = new HttpHeaders();
            headers.set("User-Agent", "Mozilla/5.0");
            HttpEntity<String> entity = new HttpEntity<>(headers);
            ResponseEntity<Object[]> responseEntity = restTemplate.exchange(url, HttpMethod.GET, entity, Object[].class);
            Object[] responseArray = responseEntity.getBody();
            if (responseArray != null && responseArray.length > 0) {
                LinkedHashMap<String, Object> responseMap = (LinkedHashMap<String, Object>) responseArray[0];
                List<Map<String, Object>> postOffices = (List<Map<String, Object>>) responseMap.get("PostOffice");
                if (postOffices != null && !postOffices.isEmpty()) {
                    Map<String, Object> firstPO = postOffices.get(0);
                    String district = firstPO.get("District").toString();
                    String state = firstPO.get("State").toString();
                    String zone = "NA";
                    Optional<StateZoneData> zoneData = stateZoneDataRepository.findByStateNameIgnoreCase(state);
                    if (zoneData.isPresent()) {
                        zone = zoneData.get().getZone();
                    }
                    Map<String, String> locationData = new HashMap<>();
                    locationData.put("district", district);
                    locationData.put("state", state);
                    locationData.put("zone", zone);
                    return ResponseEntity.ok(BaseApiResponse.builder().status(AppConstants.STATUS_OK).success(AppConstants.SUCCESS).message(AppConstants.FETCH_LOCATION).data(locationData).build());
                }
            }
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(BaseApiResponse.builder().status(AppConstants.STATUS_ERROR).success(AppConstants.FAILURE).message(AppConstants.NO_PIN_CODE).data(null).build());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(BaseApiResponse.builder().status(AppConstants.STATUS_ERROR).success(AppConstants.FAILURE).message(AppConstants.EXCEPTIONS + e.getMessage()).data(null).build());
        }
    }
}