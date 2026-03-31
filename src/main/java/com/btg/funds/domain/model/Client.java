package com.btg.funds.domain.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import com.btg.funds.domain.enums.NotificationPreference;
import com.btg.funds.domain.enums.Role;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "clients")
public class Client {
    @Id
    private String id;
    private String fullName;
    private String email;
    private String phone;
    private String password;
    private NotificationPreference notificationPreference;
    @Builder.Default
    private BigDecimal balance = BigDecimal.valueOf(500000);
    @Builder.Default
    private List<ActiveFund> activeFunds = new ArrayList<>();
    @Builder.Default
    private Set<Role> roles = new HashSet<>();
}