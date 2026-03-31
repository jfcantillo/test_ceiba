package com.btg.funds.dto.response;

import java.math.BigDecimal;
import java.util.List;

import com.btg.funds.domain.enums.NotificationPreference;
import com.btg.funds.domain.model.ActiveFund;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ClientProfileResponse {
    private String id;
    private String fullName;
    private String email;
    private String phone;
    private NotificationPreference notificationPreference;
    private BigDecimal balance;
    private List<ActiveFund> activeFunds;
}