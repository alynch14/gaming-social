package com.gamingsocial.dto.request;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class ReviewRequest {
    @NotNull @Min(1) @Max(10)
    private Integer rating;

    @Size(max = 5000)
    private String content;
}
