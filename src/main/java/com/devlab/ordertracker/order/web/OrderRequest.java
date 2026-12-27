package com.devlab.ordertracker.order.web;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

// Həm yaratma, həm də redaktə üçün istifadə olunur: redaktə məhsul siyahısını tam əvəz edir
public record OrderRequest(@NotEmpty @Size(max = 100) List<@NotNull @Valid OrderItemRequest> items) {
}
