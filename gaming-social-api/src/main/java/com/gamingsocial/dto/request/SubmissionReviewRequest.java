package com.gamingsocial.dto.request;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class SubmissionReviewRequest {
    @Size(max = 500)
    private String reviewNote;
}
