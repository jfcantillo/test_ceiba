package com.btg.funds.dto.response;

import java.math.BigDecimal;
import java.time.Instant;

import com.btg.funds.domain.enums.NotificationPreference;
import com.btg.funds.domain.enums.TransactionType;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class TransactionResponse {
    private String id;
    private String clientId;
    private String clientName;
    private String fundId;
    private String fundName;
    private TransactionType type;
    private BigDecimal amount;
    private Instant createdAt;
    private NotificationPreference notificationChannel;
    private String notificationTarget;
}