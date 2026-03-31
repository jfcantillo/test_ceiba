package com.btg.funds.domain.model;

import java.math.BigDecimal;
import java.time.Instant;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ActiveFund {
    private String fundId;
    private String fundName;
    private BigDecimal amount;
    private Instant openedAt;
}