package com.farmatrade.billing.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SaleCompletedRequest {

    @NotNull(message = "Sale ID is required")
    @Positive(message = "Sale ID must be greater than 0")
    private Long saleId;

    @NotNull(message = "Buyer ID is required")
    @Positive(message = "Buyer ID must be greater than 0")
    private Long buyerId;

    @NotNull(message = "Farmer ID is required")
    @Positive(message = "Farmer ID must be greater than 0")
    private Long farmerId;

    @NotNull(message = "Amount is required")
    @Positive(message = "Amount must be greater than 0")
    private Double amount;

    @NotBlank(message = "Lot Number is required")
    private String lotNumber;
}
