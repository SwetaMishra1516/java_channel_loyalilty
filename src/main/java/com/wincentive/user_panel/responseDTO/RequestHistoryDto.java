package com.wincentive.user_panel.responseDTO;

import lombok.Builder;
import lombok.Data;
import java.util.Date;

@Data
@Builder
public class RequestHistoryDto {
    private Date dateOfRequest;
    private Date dateOfApproval;
    private String approvedBy;
}
