package com.btg.funds.domain.model;

import java.math.BigDecimal;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import com.btg.funds.domain.enums.FundCategory;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "funds")
public class Fund {
    @Id
    private String id;
    private String name;
    private BigDecimal minimumAmount;
    private FundCategory category;
    private boolean active;
}