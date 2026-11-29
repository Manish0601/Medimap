package com.medimap.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record StockRequest(@NotNull Long medicineId,
                           @NotNull @Min(0) Integer quantity,
                           @NotNull @DecimalMin("0.0") BigDecimal price) {}
