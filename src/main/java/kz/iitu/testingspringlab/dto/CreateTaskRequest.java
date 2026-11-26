package kz.iitu.testingspringlab.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateTaskRequest(

        @NotBlank(message = "Title must not be empty")
        @Size(max = 255, message = "Title is too long")
        String title

) {
}