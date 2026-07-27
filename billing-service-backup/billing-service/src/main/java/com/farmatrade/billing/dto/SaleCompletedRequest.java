package com.farmatrade.billing.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SaleCompletedRequest {

    private Long saleId;
    private Long buyerId;
    private Long farmerId;
    private Double amount;
    private String lotNumber;
}
