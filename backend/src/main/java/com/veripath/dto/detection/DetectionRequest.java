package com.veripath.dto.detection;

import com.veripath.entity.enums.InputType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record DetectionRequest(
        @NotNull(message = "Input type is required.")
        InputType inputType,

        @NotBlank(message = "Content must not be blank.")
        @Size(max = 12000, message = "Content exceeds the maximum allowed length.")
        String content
) {
}