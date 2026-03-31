package com.btg.funds.config;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.btg.funds.domain.enums.FundCategory;
import com.btg.funds.domain.model.Fund;
import com.btg.funds.repository.FundRepository;

@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner loadFunds(FundRepository fundRepository) {
        return args -> {
            if (fundRepository.count() == 0) {
                fundRepository.saveAll(List.of(
                        Fund.builder().id("1").name("FPV_BTG_PACTUAL_RECAUDADORA")
                                .minimumAmount(new BigDecimal("75000")).category(FundCategory.FPV).active(true).build(),
                        Fund.builder().id("2").name("FPV_BTG_PACTUAL_ECOPETROL")
                                .minimumAmount(new BigDecimal("125000")).category(FundCategory.FPV).active(true).build(),
                        Fund.builder().id("3").name("DEUDAPRIVADA")
                                .minimumAmount(new BigDecimal("50000")).category(FundCategory.FIC).active(true).build(),
                        Fund.builder().id("4").name("FDO-ACCIONES")
                                .minimumAmount(new BigDecimal("250000")).category(FundCategory.FIC).active(true).build(),
                        Fund.builder().id("5").name("FPV_BTG_PACTUAL_DINAMICA")
                                .minimumAmount(new BigDecimal("100000")).category(FundCategory.FPV).active(true).build()));
            }
        };
    }
}