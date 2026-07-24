package com.adventurebook.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public class ChoiceRequest {

    @NotNull(message = "optionIndex is required")
    @PositiveOrZero(message = "optionIndex must be >= 0")
    private Integer optionIndex;

    public Integer getOptionIndex() {
        return optionIndex;
    }

    public void setOptionIndex(Integer optionIndex) {
        this.optionIndex = optionIndex;
    }
}
