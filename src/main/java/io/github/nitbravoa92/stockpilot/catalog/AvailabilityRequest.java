package io.github.nitbravoa92.stockpilot.catalog;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;

public record AvailabilityRequest(@NotNull @JsonProperty("isActive") Boolean isActive) {
}
