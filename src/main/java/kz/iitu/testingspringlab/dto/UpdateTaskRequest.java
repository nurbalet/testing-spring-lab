package kz.iitu.testingspringlab.dto;

import jakarta.validation.constraints.NotNull;

public record UpdateTaskRequest(

        @NotNull(message = "Completed status is required")
        Boolean completed

) {
}