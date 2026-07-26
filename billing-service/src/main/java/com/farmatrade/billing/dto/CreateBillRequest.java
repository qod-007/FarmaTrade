package com.farmatrade.billing.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateBillRequest {

    private String billNumber;
    private String customerName;
    private String medicineName;
    private Integer quantity;
    private BigDecimal price;
    private LocalDate billingDate;
}
