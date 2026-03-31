package com.btg.funds.dto.response;

import java.math.BigDecimal;

import com.btg.funds.domain.enums.FundCategory;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class FundResponse {
    private String id;
    private String name;
    private BigDecimal minimumAmount;
    private FundCategory category;
    private boolean active;
}