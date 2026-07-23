package com.farmatrade.logistics.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record OptInRequest(
        @NotNull Long lotId,
        @NotNull Long farmerId,
        @NotNull Long buyerId,
        @NotBlank String farmerAddress
) {
}
