package com.medimap.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record InventoryRequest(@NotBlank String name, @NotNull @Min(0) Integer quantity, @NotNull @DecimalMin("0.0") BigDecimal price,
                               String composition, String uses) {}
